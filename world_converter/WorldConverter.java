import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.LongAdder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Copies a world and gives everything in the copy its new name, following renames.txt. The original is only ever read.
 * See README.md next to this file.
 */
public final class WorldConverter {
	private static final int SECTOR = 4096;
	private static final Set<String> TEXT = Set.of("json", "json5", "mcfunction", "mcmeta", "properties", "toml", "ini", "txt", "snbt", "lang", "cfg", "yml", "yaml");
	/** Anything that still looks like us after converting. It may be harmless, but a person should look at it. */
	private static final Pattern LEFTOVER = Pattern.compile("[a-z0-9_]*(?:espresso_?flavored|peach_?flavored|zetas_?genesis)[a-z0-9_:./-]*");

	private final Map<String, String> namespaces = new HashMap<>();
	private final Map<String, String> exact = new HashMap<>();
	private Pattern names;
	private byte[][] needles;

	private final Map<String, LongAdder> renamed = new ConcurrentHashMap<>();
	private final Map<String, LongAdder> leftovers = new ConcurrentHashMap<>();
	private final Map<String, String> unknown = new ConcurrentHashMap<>();
	private final Map<String, String> warnings = new ConcurrentHashMap<>();
	private final List<String> errors = java.util.Collections.synchronizedList(new ArrayList<>());
	private final LongAdder files = new LongAdder();
	private final LongAdder chunks = new LongAdder();
	private final LongAdder chunksChanged = new LongAdder();

	private WorldConverter() {}

	public static void main(final String[] args) throws Exception {
		final List<String> paths = new ArrayList<>();
		Path rules = null;
		Path mod = null;
		for (int i = 0; i < args.length; i++) {
			if (args[i].equals("--rules") && i + 1 < args.length) {
				rules = Path.of(args[++i]);
			} else if (args[i].equals("--mod") && i + 1 < args.length) {
				mod = Path.of(args[++i]);
			} else {
				paths.add(args[i]);
			}
		}
		if (paths.size() != 2) {
			System.err.println("Use: java WorldConverter.java <old world folder> <new folder> [--mod <Reticula jar>] [--rules <renames.txt>]");
			System.exit(2);
		}
		final Path from = Path.of(paths.get(0)).toAbsolutePath().normalize();
		final Path to = Path.of(paths.get(1)).toAbsolutePath().normalize();
		if (rules == null) {
			final String source = System.getProperty("jdk.launcher.sourcefile");
			rules = source == null ? Path.of("renames.txt") : Path.of(source).toAbsolutePath().resolveSibling("renames.txt");
		}
		System.exit(new WorldConverter().run(from, to, rules, mod) ? 0 : 1);
	}

	private boolean run(final Path from, final Path to, final Path rules, final Path mod) throws Exception {
		final Path working = to.resolveSibling(to.getFileName() + ".unfinished");
		if (!Files.isDirectory(from)) {
			return stop("There is no folder " + from);
		}
		if (Files.exists(to) || Files.exists(working)) {
			return stop("Something is already there, and it won't be overwritten: " + (Files.exists(to) ? to : working));
		}
		if (to.startsWith(from) || from.startsWith(to)) {
			return stop("The new folder can't be inside the old one, or the other way around");
		}
		if (inUse(from.resolve("session.lock"))) {
			return stop("This world is open. Stop the server or leave the world first");
		}
		readRules(rules);

		final Map<Path, BasicFileAttributes> before = list(from);
		System.out.println("Converting " + before.size() + " files");
		Files.createDirectories(working);
		inParallel(before.keySet().stream().toList(), file -> convertFile(from, working, file));

		// A server that was started in the meantime would leave half of the copy newer than the other half.
		final Map<Path, BasicFileAttributes> after = list(from);
		if (!before.keySet().equals(after.keySet()) || before.entrySet().stream().anyMatch(entry -> changed(entry.getValue(), after.get(entry.getKey())))) {
			this.errors.add("The old world changed while it was being copied. Stop the server and start over");
		}

		System.out.println("Reading the new copy back");
		final Set<String> known = mod == null ? null : knownNames(mod);
		inParallel(list(working).keySet().stream().toList(), file -> checkFile(working, file, known));

		final String report = report(from, to, mod);
		Files.writeString(to.resolveSibling(to.getFileName() + "-report.txt"), report);
		System.out.println(report);
		if (!this.errors.isEmpty()) {
			return stop("It did NOT work. Don't use " + working);
		}
		Files.move(working, to);
		System.out.println("Done: " + to);
		return true;
	}

	private static boolean stop(final String why) {
		System.err.println(why);
		return false;
	}

	private static boolean changed(final BasicFileAttributes before, final BasicFileAttributes after) {
		return before.size() != after.size() || !before.lastModifiedTime().equals(after.lastModifiedTime());
	}

	private static boolean inUse(final Path lock) {
		if (!Files.exists(lock)) {
			return false;
		}
		try (FileChannel channel = FileChannel.open(lock, StandardOpenOption.WRITE); var held = channel.tryLock()) {
			return held == null;
		} catch (final IOException e) {
			return true;
		}
	}

	private static Map<Path, BasicFileAttributes> list(final Path root) throws IOException {
		final Map<Path, BasicFileAttributes> found = new TreeMap<>();
		Files.walkFileTree(root, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(final Path file, final BasicFileAttributes attributes) {
				if (!file.getFileName().toString().equals("session.lock")) {
					found.put(file, attributes);
				}
				return FileVisitResult.CONTINUE;
			}
		});
		return found;
	}

	private interface Job {
		void run(Path file) throws Exception;
	}

	private void inParallel(final List<Path> jobs, final Job job) throws Exception {
		final int threads = Math.max(1, Math.min(6, Runtime.getRuntime().availableProcessors() / 2));
		try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
			final List<Future<?>> running = new ArrayList<>();
			for (final Path file : jobs) {
				running.add(pool.submit(() -> {
					try {
						job.run(file);
					} catch (final Exception | StackOverflowError e) {
						this.errors.add(file + ": " + e);
					}
				}));
			}
			for (final Future<?> one : running) {
				one.get();
			}
		}
	}

	// ---- Names ----

	private void readRules(final Path file) throws IOException {
		int number = 0;
		for (final String raw : Files.readAllLines(file)) {
			number++;
			final String line = raw.replaceFirst("#.*", "").strip();
			if (line.isEmpty()) {
				continue;
			}
			final String[] sides = line.split("\\s*->\\s*");
			final boolean whole = sides.length == 2 && sides[0].matches("[a-z0-9_.-]+:\\*") && sides[1].matches("[a-z0-9_.-]+:\\*");
			final boolean one = sides.length == 2 && sides[0].matches("[a-z0-9_.-]+:[a-z0-9_./-]+") && sides[1].matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
			if (!whole && !one) {
				throw new IOException(file + " line " + number + " isn't a rename: " + raw);
			}
			final String old = whole ? this.namespaces.put(sides[0].replace(":*", ""), sides[1].replace(":*", "")) : this.exact.put(sides[0], sides[1]);
			if (old != null) {
				throw new IOException(file + " line " + number + " renames something a second time: " + raw);
			}
		}
		final Set<String> all = new HashSet<>(this.namespaces.keySet());
		this.exact.keySet().forEach(id -> all.add(id.substring(0, id.indexOf(':'))));
		if (all.isEmpty()) {
			throw new IOException(file + " has no renames in it");
		}
		this.names = Pattern.compile("(?<![a-z0-9_])(" + String.join("|", all.stream().map(Pattern::quote).toList()) + ")(?![a-z0-9_])(?::([a-z0-9_./-]+))?");
		this.needles = all.stream().map(name -> name.getBytes(StandardCharsets.ISO_8859_1)).toArray(byte[][]::new);
	}

	private String rename(final String text) {
		final Matcher matcher = this.names.matcher(text);
		StringBuilder out = null;
		int copied = 0;
		while (matcher.find()) {
			final String namespace = matcher.group(1);
			final String path = matcher.group(2);
			final String old = matcher.group();
			String now = path == null ? null : this.exact.get(old);
			if (now == null) {
				final String other = this.namespaces.get(namespace);
				if (other == null) {
					continue;
				}
				now = path == null ? other : other + ":" + path;
			}
			if (out == null) {
				out = new StringBuilder(text.length());
			}
			out.append(text, copied, matcher.start()).append(now);
			copied = matcher.end();
			this.renamed.computeIfAbsent(old + " -> " + now, key -> new LongAdder()).increment();
		}
		return out == null ? text : out.append(text, copied, text.length()).toString();
	}

	private boolean mentionsUs(final byte[] data) {
		for (final byte[] needle : this.needles) {
			outer:
			for (int i = 0; i <= data.length - needle.length; i++) {
				if (data[i] != needle[0]) {
					continue;
				}
				for (int j = 1; j < needle.length; j++) {
					if (data[i + j] != needle[j]) {
						continue outer;
					}
				}
				return true;
			}
		}
		return false;
	}

	// ---- Files ----

	private void convertFile(final Path from, final Path to, final Path file) throws IOException {
		final Path relative = from.relativize(file);
		Path target = to;
		for (final Path part : relative) {
			target = target.resolve(rename(part.toString()));
		}
		Files.createDirectories(target.getParent());
		final String name = file.getFileName().toString();
		if (name.endsWith(".mcc")) {
			return; // Goes along with its region file.
		}
		final byte[] data = Files.readAllBytes(file);
		final byte[] result = name.endsWith(".mca") ? convertRegion(data, file, target) : convertBytes(data, relative.toString());
		Files.write(target, result, StandardOpenOption.CREATE_NEW);
		Files.setLastModifiedTime(target, Files.getLastModifiedTime(file));
		this.files.increment();
	}

	private byte[] convertBytes(final byte[] data, final String name) throws IOException {
		if (isGzip(data)) {
			final byte[] plain = new GZIPInputStream(new ByteArrayInputStream(data)).readAllBytes();
			if (!mentionsUs(plain)) {
				return data;
			}
			return gzip(plain.length > 0 && plain[0] == 10 ? new Nbt(plain, name).convert() : convertText(plain));
		}
		if (data.length > 3 && data[0] == 'P' && data[1] == 'K') {
			return convertZip(data, name);
		}
		if (!mentionsUs(data)) {
			return data;
		}
		if (data[0] == 10) {
			return new Nbt(data, name).convert();
		}
		final String ending = name.substring(name.lastIndexOf('.') + 1).toLowerCase(java.util.Locale.ROOT);
		if (TEXT.contains(ending)) {
			return convertText(data);
		}
		this.warnings.put("Copied as it was, though it holds an old name: " + name, "");
		return data;
	}

	/** Our names are plain ASCII, so reading text one byte per letter keeps everything else as it was. */
	private byte[] convertText(final byte[] data) {
		return rename(new String(data, StandardCharsets.ISO_8859_1)).getBytes(StandardCharsets.ISO_8859_1);
	}

	private byte[] convertZip(final byte[] data, final String name) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		boolean changed = false;
		try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(data)); ZipOutputStream out = new ZipOutputStream(bytes)) {
			for (ZipEntry entry = in.getNextEntry(); entry != null; entry = in.getNextEntry()) {
				final byte[] old = in.readAllBytes();
				final byte[] now = entry.isDirectory() ? old : convertBytes(old, name + "/" + entry.getName());
				final String newName = rename(entry.getName());
				changed |= !newName.equals(entry.getName()) || !Arrays.equals(old, now);
				final ZipEntry copy = new ZipEntry(newName);
				if (entry.getTime() >= 0) {
					copy.setTime(entry.getTime());
				}
				out.putNextEntry(copy);
				out.write(now);
				out.closeEntry();
			}
		}
		return changed ? bytes.toByteArray() : data;
	}

	private static boolean isGzip(final byte[] data) {
		return data.length > 2 && (data[0] & 255) == 0x1f && (data[1] & 255) == 0x8b;
	}

	private static byte[] gzip(final byte[] data) throws IOException {
		final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (GZIPOutputStream out = new GZIPOutputStream(bytes)) {
			out.write(data);
		}
		return bytes.toByteArray();
	}

	// ---- Region files ----

	private static int readInt(final byte[] data, final int at) {
		return (data[at] & 255) << 24 | (data[at + 1] & 255) << 16 | (data[at + 2] & 255) << 8 | data[at + 3] & 255;
	}

	private static void writeInt(final byte[] data, final int at, final int value) {
		data[at] = (byte) (value >>> 24);
		data[at + 1] = (byte) (value >>> 16);
		data[at + 2] = (byte) (value >>> 8);
		data[at + 3] = (byte) value;
	}

	private static byte[] unpack(final byte[] data, final int type) throws IOException {
		return switch (type) {
			case 1 -> new GZIPInputStream(new ByteArrayInputStream(data)).readAllBytes();
			case 2 -> new InflaterInputStream(new ByteArrayInputStream(data)).readAllBytes();
			case 3 -> data;
			default -> throw new UnsupportedOperationException("Chunks are packed in a way this tool can't read (type " + type
					+ "). Set region-file-compression=deflate, then run the server once with --forceUpgrade --recreateRegionFiles");
		};
	}

	private static Path outside(final Path region, final int slot) {
		final String[] parts = region.getFileName().toString().split("\\.");
		final int x = Integer.parseInt(parts[1]) * 32 + slot % 32;
		final int z = Integer.parseInt(parts[2]) * 32 + slot / 32;
		return region.resolveSibling("c." + x + "." + z + ".mcc");
	}

	private byte[] convertRegion(final byte[] data, final Path file, final Path target) throws IOException {
		if (data.length < 2 * SECTOR) {
			return data;
		}
		final byte[] header = Arrays.copyOf(data, 2 * SECTOR);
		final ByteArrayOutputStream body = new ByteArrayOutputStream(data.length);
		for (int slot = 0; slot < 1024; slot++) {
			final int place = readInt(data, slot * 4);
			if (place == 0) {
				continue;
			}
			final long start = (long) (place >>> 8) * SECTOR;
			final int length = start + 5 <= data.length ? readInt(data, (int) start) : 0;
			if (start < 2 * SECTOR || length < 1 || start + 4 + length > data.length) {
				this.warnings.put("Already damaged in the old world, so Minecraft will make it again: chunk " + slot + " of " + file, "");
				writeInt(header, slot * 4, 0);
				continue;
			}
			final int type = data[(int) start + 4] & 127;
			final boolean outside = (data[(int) start + 4] & 128) != 0;
			byte[] packed = outside ? Files.readAllBytes(outside(file, slot)) : Arrays.copyOfRange(data, (int) start + 5, (int) start + 4 + length);
			byte[] plain;
			try {
				plain = unpack(packed, type);
			} catch (final IOException e) {
				this.warnings.put("Already damaged in the old world, copied as it was: chunk " + slot + " of " + file, "");
				plain = null;
			}
			this.chunks.increment();
			int newType = type;
			if (plain != null && mentionsUs(plain)) {
				final ByteArrayOutputStream bytes = new ByteArrayOutputStream(packed.length + 64);
				try (DeflaterOutputStream out = new DeflaterOutputStream(bytes)) {
					out.write(new Nbt(plain, "chunk " + slot + " of " + file).convert());
				}
				packed = bytes.toByteArray();
				newType = 2;
				this.chunksChanged.increment();
			}
			// A chunk of more than 255 sectors doesn't fit the header, and goes into a file of its own.
			final boolean big = packed.length + 5 > 255 * SECTOR;
			if (big) {
				Files.write(outside(target, slot), packed, StandardOpenOption.CREATE_NEW);
			}
			final byte[] inside = big ? new byte[0] : packed;
			final int sectors = (inside.length + 5 + SECTOR - 1) / SECTOR;
			final byte[] block = new byte[sectors * SECTOR];
			writeInt(block, 0, inside.length + 1);
			block[4] = (byte) (big ? newType | 128 : newType);
			System.arraycopy(inside, 0, block, 5, inside.length);
			writeInt(header, slot * 4, (2 + body.size() / SECTOR) << 8 | sectors);
			body.write(block);
		}
		final byte[] result = Arrays.copyOf(header, header.length + body.size());
		System.arraycopy(body.toByteArray(), 0, result, header.length, body.size());
		return result;
	}

	// ---- NBT ----

	/** Walks through NBT and swaps the strings it has to. All the bytes in between are copied, never read and written again. */
	private final class Nbt {
		private final byte[] in;
		private final String where;
		private final ByteArrayOutputStream out;
		private int at;
		private int copied;

		private Nbt(final byte[] in, final String where) {
			this.in = in;
			this.where = where;
			this.out = new ByteArrayOutputStream(in.length);
		}

		private byte[] convert() throws IOException {
			try {
				final int type = this.in[this.at++];
				string();
				value(type);
			} catch (final IndexOutOfBoundsException e) {
				throw new IOException("Broken NBT in " + this.where, e);
			}
			this.out.write(this.in, this.copied, this.in.length - this.copied);
			return this.out.toByteArray();
		}

		private int integer() {
			this.at += 4;
			return readInt(this.in, this.at - 4);
		}

		private String string() throws IOException {
			final int start = this.at;
			final int length = (this.in[start] & 255) << 8 | this.in[start + 1] & 255;
			final String old = new String(this.in, start + 2, length, StandardCharsets.ISO_8859_1);
			this.at = start + 2 + length;
			final String now = rename(old);
			if (!now.equals(old)) {
				if (now.length() > 65535) {
					throw new IOException("A text became too long in " + this.where);
				}
				this.out.write(this.in, this.copied, start - this.copied);
				this.out.write(now.length() >>> 8);
				this.out.write(now.length());
				this.out.write(now.getBytes(StandardCharsets.ISO_8859_1));
				this.copied = this.at;
			}
			return now;
		}

		private void value(final int type) throws IOException {
			switch (type) {
				case 1 -> this.at += 1;
				case 2 -> this.at += 2;
				case 3, 5 -> this.at += 4;
				case 4, 6 -> this.at += 8;
				case 7 -> skip(1);
				case 8 -> string();
				case 9 -> {
					final int inside = this.in[this.at++];
					final int size = integer();
					if (size > 0 && inside == 0) {
						throw new IOException("Broken list in " + this.where);
					}
					for (int i = 0; i < size; i++) {
						value(inside);
					}
				}
				case 10 -> {
					final Set<String> keys = new HashSet<>();
					for (int inside = this.in[this.at++]; inside != 0; inside = this.in[this.at++]) {
						final String key = string();
						if (!keys.add(key)) {
							throw new IOException("Two things would both be called " + key + " in " + this.where);
						}
						value(inside);
					}
				}
				case 11 -> skip(4);
				case 12 -> skip(8);
				default -> throw new IOException("Unknown NBT type " + type + " in " + this.where);
			}
		}

		private void skip(final int size) throws IOException {
			final long end = (long) integer() * size + this.at;
			if (end < this.at || end > this.in.length) {
				throw new IOException("Broken NBT in " + this.where);
			}
			this.at = (int) end;
		}
	}

	// ---- Checking the copy ----

	private void checkFile(final Path root, final Path file, final Set<String> known) throws IOException {
		final String name = file.getFileName().toString();
		final byte[] data = Files.readAllBytes(file);
		if (!name.endsWith(".mca")) {
			checkBytes(name.endsWith(".mcc") ? new byte[0] : isGzip(data) ? unpack(data, 1) : data, root.relativize(file).toString(), known);
			return;
		}
		for (int slot = 0; slot < 1024 && data.length >= 2 * SECTOR; slot++) {
			final int place = readInt(data, slot * 4);
			if (place == 0) {
				continue;
			}
			final int start = (place >>> 8) * SECTOR;
			final int type = data[start + 4] & 127;
			final byte[] packed = (data[start + 4] & 128) != 0 ? Files.readAllBytes(outside(file, slot))
					: Arrays.copyOfRange(data, start + 5, start + 4 + readInt(data, start));
			try {
				checkBytes(unpack(packed, type), root.relativize(file).toString(), known);
			} catch (final IOException e) {
				final String chunk = "chunk " + slot + " of ";
				if (this.warnings.keySet().stream().noneMatch(warning -> warning.contains(chunk) && warning.endsWith(name))) {
					throw e;
				}
			}
		}
	}

	private void checkBytes(final byte[] data, final String where, final Set<String> known) {
		final String text = new String(data, StandardCharsets.ISO_8859_1);
		if (text.contains("flavored") || text.contains("genesis")) {
			final Matcher old = LEFTOVER.matcher(text);
			while (old.find()) {
				this.leftovers.computeIfAbsent(old.group() + "  in " + where, key -> new LongAdder()).increment();
			}
		}
		if (known != null && !where.contains("registry_entries")) {
			for (int at = text.indexOf("reticula:"); at >= 0; at = text.indexOf("reticula:", at + 1)) {
				int end = at + 9;
				while (end < text.length() && "abcdefghijklmnopqrstuvwxyz0123456789_./-".indexOf(text.charAt(end)) >= 0) {
					end++;
				}
				final String id = text.substring(at, end);
				// The byte after a short text can be a letter by accident, so the names one letter shorter count too.
				if (!known.contains(id) && !known.contains(id.substring(0, id.length() - 1))) {
					this.unknown.putIfAbsent(id, where);
				}
			}
		}
	}

	private static final Pattern MOD_FILE = Pattern.compile("(?:^|.*/)(?:assets/([a-z0-9_.-]+)/(?:blockstates|items)|data/([a-z0-9_.-]+)/(?:recipe|advancement|loot_table"
			+ "|worldgen/(?:biome|structure|structure_set|feature|placed_feature)))/(.+)\\.json");

	private static final List<String> REGISTERED_IN_CODE = List.of("blocks/ReticulaBlockEntities", "components/ReticulaDataComponents");

	/** Block entities and data components have no file of their own, so their names come from the class that registers them. */
	private static void addWords(final Set<String> known, final byte[] code) {
		final Matcher word = Pattern.compile("(?<![A-Za-z0-9_])[a-z][a-z0-9_]+(?![A-Za-z0-9_])").matcher(new String(code, StandardCharsets.ISO_8859_1));
		while (word.find()) {
			known.add("reticula:" + word.group());
		}
	}

	private static Set<String> knownNames(final Path mod) throws IOException {
		final Set<String> known = new HashSet<>();
		final List<String> entries = new ArrayList<>();
		String language = "";
		if (Files.isDirectory(mod)) {
			for (final String part : List.of("src/main/resources", "src/main/generated")) {
				final Path root = mod.resolve(part);
				try (Stream<Path> walk = Files.walk(root)) {
					walk.forEach(path -> entries.add(root.relativize(path).toString().replace('\\', '/')));
				}
			}
			for (final String code : REGISTERED_IN_CODE) {
				addWords(known, Files.readAllBytes(mod.resolve("src/main/java/usa/reticula/" + code + ".java")));
			}
			language = Files.readString(mod.resolve("src/main/resources/assets/reticula/lang/en_us.json"));
		} else {
			try (ZipFile zip = new ZipFile(mod.toFile())) {
				zip.stream().forEach(entry -> entries.add(entry.getName()));
				for (final String code : REGISTERED_IN_CODE) {
					final ZipEntry entry = zip.getEntry("usa/reticula/" + code + ".class");
					if (entry != null) {
						try (InputStream in = zip.getInputStream(entry)) {
							addWords(known, in.readAllBytes());
						}
					}
				}
				final ZipEntry entry = zip.getEntry("assets/reticula/lang/en_us.json");
				if (entry != null) {
					try (InputStream in = zip.getInputStream(entry)) {
						language = new String(in.readAllBytes(), StandardCharsets.UTF_8);
					}
				}
			}
		}
		for (final String entry : entries) {
			final Matcher matcher = MOD_FILE.matcher(entry);
			if (matcher.matches()) {
				known.add((matcher.group(1) == null ? matcher.group(2) : matcher.group(1)) + ":" + matcher.group(3));
			}
		}
		final Matcher named = Pattern.compile("\"[a-z_]+\\.reticula\\.([a-z0-9_/]+)[\".]").matcher(language);
		while (named.find()) {
			known.add("reticula:" + named.group(1));
		}
		// Saved on players by name from code, so no file in the mod shows them.
		for (final String attachment : List.of("worn_items", "worn_backpack", "worn_hat", "worn_tool_belt", "glider_stamina", "happy_ghast_balloon_flight",
				"skin_talisman_disguise")) {
			known.add("reticula:" + attachment);
		}
		if (known.isEmpty()) {
			throw new IOException("No Reticula content found in " + mod);
		}
		return known;
	}

	// ---- Report ----

	private String report(final Path from, final Path to, final Path mod) {
		final StringBuilder text = new StringBuilder();
		text.append("Old world: ").append(from).append("\nNew world: ").append(to).append('\n');
		text.append(this.files.sum()).append(" files copied, ").append(this.chunksChanged.sum()).append(" of ").append(this.chunks.sum()).append(" chunks changed\n");
		text.append(this.renamed.size()).append(" different names changed, ").append(this.renamed.values().stream().mapToLong(LongAdder::sum).sum()).append(" times\n");
		section(text, "ERRORS", this.errors);
		section(text, "Worth a look", new TreeMap<>(this.warnings).keySet());
		section(text, "Old names still in the copy", counted(this.leftovers));
		if (mod == null) {
			text.append("\nNot checked against the mod (no --mod given)\n");
		} else {
			section(text, "Names this Reticula may not know", new TreeMap<>(this.unknown).entrySet().stream().map(entry -> entry.getKey() + "  in " + entry.getValue()).toList());
		}
		section(text, "Every name that changed", counted(this.renamed));
		return text.toString();
	}

	private static List<String> counted(final Map<String, LongAdder> counts) {
		return new TreeMap<>(counts).entrySet().stream().map(entry -> entry.getKey() + "  (" + entry.getValue().sum() + "x)").toList();
	}

	private static void section(final StringBuilder text, final String title, final java.util.Collection<String> lines) {
		text.append('\n').append(title).append(": ").append(lines.isEmpty() ? "none" : lines.size()).append('\n');
		lines.forEach(line -> text.append("  ").append(line).append('\n'));
	}
}
