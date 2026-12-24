package se.rob.betlehem;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.regex.*;

/** Hämtar version.json och, om den är nyare, själva spelfilen. Filen används bara om kontrollsumman stämmer. */
class Updater {
  final String base; final File dir; int app; String apk;
  Updater(String base, File dir) { this.base = base; this.dir = dir; }
  File file(int v) { return new File(dir, "spel-" + v + ".html"); }
  /** Högsta hämtade version, eller 0. */
  int stored() {
    int best = 0; String[] l = dir.list(); if (l == null) return 0;
    for (String n : l) { Matcher m = Pattern.compile("spel-(\\d{1,8})\\.html").matcher(n); if (m.matches()) best = Math.max(best, Integer.parseInt(m.group(1))); }
    return best;
  }
  void prune(int keep) { int v; while ((v = stored()) > keep) file(v).delete(); }
  void cleanBelow(int v) { String[] l = dir.list(); if (l != null) for (String n : l) { Matcher m = Pattern.compile("spel-(\\d{1,8})\\.html").matcher(n); if (m.matches() && Integer.parseInt(m.group(1)) < v) new File(dir, n).delete(); } }
  /** Returnerar ny version om en laddades ner, annars 0. */
  int check(int current, int bad) throws Exception {
    String j = new String(get("version.json?t=" + System.currentTimeMillis(), 20000), "UTF-8");
    String a = find(j, "\"app\"\\s*:\\s*(\\d{1,8})"); app = a == null ? 0 : Integer.parseInt(a);
    apk = find(j, "\"apk\"\\s*:\\s*\"([\\w.-]+)\"");
    int v = Integer.parseInt(find(j, "\"spel\"\\s*:\\s*(\\d{1,8})"));
    if (v <= current || v == bad) return 0;
    String name = find(j, "\"fil\"\\s*:\\s*\"([\\w.-]+)\""), sha = find(j, "\"sha256\"\\s*:\\s*\"([0-9a-f]{64})\"");
    byte[] b = get(name, 12000000);
    StringBuilder h = new StringBuilder();
    for (byte x : MessageDigest.getInstance("SHA-256").digest(b)) h.append(String.format("%02x", x));
    if (!h.toString().equals(sha)) throw new IOException("fel kontrollsumma");
    dir.mkdirs(); File t = new File(dir, "tmp");
    try (FileOutputStream o = new FileOutputStream(t)) { o.write(b); o.getFD().sync(); }
    Files.move(t.toPath(), file(v).toPath(), StandardCopyOption.REPLACE_EXISTING);
    return v;
  }
  static String find(String s, String re) { Matcher m = Pattern.compile(re).matcher(s); return m.find() ? m.group(1) : null; }
  byte[] get(String p, int max) throws IOException {
    HttpURLConnection c = (HttpURLConnection) new URL(base + p).openConnection();
    c.setConnectTimeout(8000); c.setReadTimeout(20000); c.setUseCaches(false);
    try {
      if (c.getResponseCode() != 200) throw new IOException("http " + c.getResponseCode());
      ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[16384]; int n;
      try (InputStream i = c.getInputStream()) { while ((n = i.read(b)) > 0) { o.write(b, 0, n); if (o.size() > max) throw new IOException("för stor"); } }
      return o.toByteArray();
    } finally { c.disconnect(); }
  }
}
