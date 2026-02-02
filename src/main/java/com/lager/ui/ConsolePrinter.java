package com.lager.ui;

import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Zentrale Ausgabe-Hilfe für die CLI.
 * Damit fliegt System.out/err nicht quer durch alle Klassen.
 */
public final class ConsolePrinter {

    /**
     * Aktivierbar via JVM-Flag: -Dlager.debug=true
     */
    private static final boolean DEBUG = Boolean.getBoolean("lager.debug");

    /**
     * Nur falls die Konsole Umlaute/UTF-8 falsch darstellt:
     * aktivierbar via JVM-Flag: -Dlager.forceUtf8=true
     *
     * Default bleibt unverändert (System.out/err Charset).
     */
    private static final boolean FORCE_UTF8 = Boolean.getBoolean("lager.forceUtf8");

    private static final PrintWriter OUT = createOutWriter();
    private static final PrintWriter ERR = createErrWriter();

    private ConsolePrinter() {
        // utility class
    }

    private static PrintWriter createOutWriter() {
        if (!FORCE_UTF8) {
            return new PrintWriter(System.out, true);
        }
        return new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true);
    }

    private static PrintWriter createErrWriter() {
        if (!FORCE_UTF8) {
            return new PrintWriter(System.err, true);
        }
        return new PrintWriter(new OutputStreamWriter(System.err, StandardCharsets.UTF_8), true);
    }

    public static void info(String msg) {
        OUT.println(msg);
    }

    public static void success(String msg) {
        OUT.println("[OK] " + msg);
    }

    public static void warn(String msg) {
        OUT.println("[WARN] " + msg);
    }

    public static void error(String msg) {
        ERR.println("[FEHLER] " + msg);
    }

    public static void prompt(String msg) {
        OUT.print(msg);
        OUT.flush();
    }

    /**
     * Kurzer, menschenlesbarer DB-Fehler.
     * Details nur im Debug-Modus (-Dlager.debug=true).
     */
    public static void dbError(String userMessage, Exception e) {
        error(userMessage);
        if (DEBUG && e != null) {
            ERR.println("[DEBUG] Charset.defaultCharset(): " + Charset.defaultCharset().displayName());
            e.printStackTrace(ERR);
        }
    }

}
