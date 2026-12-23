"""Run the production media-copy method on a temporary filesystem (not Android UI)."""
import glob
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'TMessagesProj/src/main/java/org/telegram/messenger/YumigramDeletedArchive.java'
JAVAC = shutil.which('javac') or next(iter(glob.glob('/data/android-local/amazon-corretto-17*/bin/javac')), None)

@unittest.skipUnless(JAVAC, 'JDK is unavailable')
class MediaCopyJavaTests(unittest.TestCase):
    def test_copy_bounds_quota_and_changed_source(self):
        text = SOURCE.read_text()
        method = text.split('    public static String copyCachedMedia(', 1)[1].split('    private final long userId;', 1)[0]
        program = r'''
import java.io.*;
import java.nio.file.*;
class MediaCopyHarness {
    static File dir;
    static File mediaDirectory(long user) { return dir; }
    static File mediaFile(long user, String name) { return new File(dir, name); }
    public static String copyCachedMedia(''' + method + r'''
    static class UnstableFile extends File {
        int checks;
        UnstableFile(String path) { super(path); }
        @Override public long lastModified() { return super.lastModified() + ++checks; }
    }
    static class ReportedSizeFile extends File {
        long reported;
        ReportedSizeFile(String path, long size) { super(path); reported = size; }
        @Override public long length() { return reported; }
    }
    static void check(boolean v) { if (!v) throw new AssertionError(); }
    public static void main(String[] args) throws Exception {
        File root = Files.createTempDirectory("yumi-copy-test").toFile();
        dir = new File(root, "archive");
        File source = new File(root, "image.jpg");
        Files.write(source.toPath(), new byte[]{1,2,3,4});
        String name = copyCachedMedia(1, 10, 20, source);
        check("10_20.jpg".equals(name));
        check(java.util.Arrays.equals(Files.readAllBytes(new File(dir, name).toPath()), new byte[]{1,2,3,4}));
        check(copyCachedMedia(1, 10, 21, new UnstableFile(source.getPath())) == null);
        check(!new File(dir, "10_21.jpg").exists() && !new File(dir, "10_21.jpg.tmp").exists());
        check(copyCachedMedia(1, 10, 24, new ReportedSizeFile(source.getPath(), 3)) == null); // growth
        check(copyCachedMedia(1, 10, 25, new ReportedSizeFile(source.getPath(), 5)) == null); // truncation
        check(!new File(dir, "10_24.jpg.tmp").exists() && !new File(dir, "10_25.jpg.tmp").exists());
        File big = new File(root, "big.bin");
        try (RandomAccessFile f = new RandomAccessFile(big, "rw")) { f.setLength(64L*1024*1024+1); }
        check(copyCachedMedia(1, 10, 22, big) == null);
        File quota = new File(dir, "quota.bin");
        try (RandomAccessFile f = new RandomAccessFile(quota, "rw")) { f.setLength(1024L*1024*1024); }
        check(copyCachedMedia(1, 10, 23, source) == null);
        check(!new File(dir, "10_23.jpg.tmp").exists());
        for (File f : dir.listFiles()) f.delete();
        dir.delete(); source.delete(); big.delete(); root.delete();
    }
}
'''
        with tempfile.TemporaryDirectory() as temp:
            src = Path(temp) / 'MediaCopyHarness.java'
            src.write_text(program)
            java = str(Path(JAVAC).with_name('java'))
            subprocess.run([JAVAC, str(src)], check=True, capture_output=True, text=True, timeout=60)
            subprocess.run([java, '-cp', temp, 'MediaCopyHarness'], check=True, capture_output=True, text=True, timeout=60)

if __name__ == '__main__':
    unittest.main()
