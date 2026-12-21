import java.io.BufferedOutputStream;
import java.lang.module.ModuleFinder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Provide the same classes/ entries as a JMOD for JDKs that omit the jmods directory. */
public final class ExportJavaBase {
    public static void main(String[] args) throws Exception {
        try (var base = ModuleFinder.ofSystem().find("java.base").orElseThrow().open();
             var resources = base.list();
             var archive = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(Path.of(args[0]))))) {
            archive.setLevel(Deflater.NO_COMPRESSION);
            for (var name : resources.filter(path -> path.endsWith(".class")).toList()) {
                archive.putNextEntry(new ZipEntry("classes/" + name));
                try (var stream = base.open(name).orElseThrow()) {
                    stream.transferTo(archive);
                }
                archive.closeEntry();
            }
        }
    }
}
