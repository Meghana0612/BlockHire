package com.blockhire.desktop.ui.common;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public final class FileOpenUtil {

    private FileOpenUtil() {
    }

    /**
     * Writes the given bytes to a temp file and opens it with the
     * operating system's default application for that file type
     * (a real PDF viewer, since these are always PDFs in this app).
     */
    public static void openPdfBytes(byte[] bytes, String suggestedName) throws IOException {
        String safeName = suggestedName == null ? "document.pdf" : suggestedName;
        if (!safeName.toLowerCase().endsWith(".pdf")) {
            safeName = safeName + ".pdf";
        }

        File tempFile = File.createTempFile("blockhire_", "_" + safeName);
        tempFile.deleteOnExit();

        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(bytes);
        }

        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            Desktop.getDesktop().open(tempFile);
        } else {
            throw new IOException("Cannot open files automatically on this system. "
                    + "File was saved to: " + tempFile.getAbsolutePath());
        }
    }
}