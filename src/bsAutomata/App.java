package bsAutomata;

import java.io.*;
import java.util.*;

public class App {

    // ── prefijo bs (Basantes) ──────────────────────────────────────────────

    // Credenciales de los dos usuarios
    static final String[][] bsUsuarios = {
        {"basantes", "1234"},
        {"pat_mic",  "1234"}
    };

    // Datos del estudiante
    static final String bsCedula  = "..........31";   // <- coloca tu cédula completa
    static final String bsNombre  = "Basantes Sebastian"; // <- coloca tu nombre completo
    static final String bsArchivo = "BasantesSebastian.csv";

    // Últimos 2 dígitos de la cédula → BOMB-31
    static final String bsBomba = "BOMB-31";

    // ── main ──────────────────────────────────────────────────────────────
    public static void main(String[] bsArgs) {
        Scanner bsScanner = new Scanner(System.in);

        bsAutenticar(bsScanner);
        bsMostrarAcceso();
        List<String[]> bsCoordenadas = bsLeerCSV(bsScanner);
        bsMostrarBomba(bsCoordenadas);
        bsFirma();

        bsScanner.close();
    }

    // ── a. AUTENTICACIÓN ──────────────────────────────────────────────────
    static void bsAutenticar(Scanner bsScanner) {
        int bsIntentos = 0;
        boolean bsAcceso = false;

        while (bsIntentos < 3 && !bsAcceso) {
            System.out.println("  ");
            System.out.println("_____________________________________");
            System.out.println("BIENVENIDO AL SISTEMA DE ATAQUE RUSO");
            System.out.println("_____________________________________");
            System.out.println("Tienes 3 intentos para ingresar tus credenciales.");
            System.out.println("PILAS no te olvides: Usuario (pat_mic o basantes) y Contraseña (1234)");
            System.out.println("_____________________________________ ");
            System.out.print("INGRESE SU USUARIO : ");
            String bsUser = bsScanner.nextLine().trim();
            System.out.print("INGRESE LA CONTRASEÑA : ");
            String bsPass = bsScanner.nextLine().trim();

            bsIntentos++;
            bsAcceso = bsValidarCredencial(bsUser, bsPass);

            if (!bsAcceso) {
                // Extraer apellido del usuario ingresado para el mensaje
                String bsApellido = bsUser.contains("_") ? bsUser.split("_")[0] : bsUser;
                System.out.println(bsApellido + " eres un intruso...");
                if (bsIntentos < 3) {
                    System.out.println("Intentos restantes: " + (3 - bsIntentos));
                }
            }
        }

        if (!bsAcceso) {
            System.out.println("\nAcceso denegado. Cerrando programa.");
            System.exit(0);
        }
    }

    static boolean bsValidarCredencial(String bsUser, String bsPass) {
        for (String[] bsCred : bsUsuarios) {
            if (bsCred[0].equals(bsUser) && bsCred[1].equals(bsPass)) {
                return true;
            }
        }
        return false;
    }

    // ── MOSTRAR ACCESO ────────────────────────────────────────────────────
    static void bsMostrarAcceso() {
        System.out.println("\n[+] ACCESO:");
        System.out.println(bsCedula + " - " + bsNombre);
    }

    // ── LEER CSV + LOADING ────────────────────────────────────────────────
    static List<String[]> bsLeerCSV(Scanner bsScanner) {
        List<String[]> bsLista = new ArrayList<>();

        System.out.println("\n[+] COORDENADAS UCRANIANAS:");
        System.out.printf("%-6s | %-10s | %-6s | %-6s | %-10s | %-6s | %-6s | %s%n",
            "Loading", "Geoposición", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Tipo Arsenal");
        System.out.println("-".repeat(75));

        try (BufferedReader bsBr = new BufferedReader(new FileReader(bsArchivo))) {
            String bsLinea;
            boolean bsPrimera = true;

            while ((bsLinea = bsBr.readLine()) != null) {
                if (bsPrimera) { bsPrimera = false; continue; } // saltar encabezado
                if (bsLinea.trim().isEmpty()) continue;

                String[] bsCols = bsLinea.split(";", -1);
                if (bsCols.length < 7) continue;

                // Limpiar espacios
                for (int i = 0; i < bsCols.length; i++) bsCols[i] = bsCols[i].trim();

                // Animación de loading
                bsAnimarLoading();

                // Mostrar fila
                System.out.printf("%-6s | %-10s | %-6s | %-6s | %-10s | %-6s | %-6s | %s%n",
                    "100%",
                    bsCols.length > 0 ? bsCols[0] : "",
                    bsCols.length > 1 ? bsCols[1] : "",
                    bsCols.length > 2 ? bsCols[2] : "",
                    bsCols.length > 3 ? bsCols[3] : "",
                    bsCols.length > 4 ? bsCols[4] : "",
                    bsCols.length > 5 ? bsCols[5] : "",
                    bsCols.length > 6 ? bsCols[6] : ""
                );

                bsLista.add(bsCols);
            }

        } catch (FileNotFoundException bsEx) {
            System.out.println("[!] Archivo " + bsArchivo + " no encontrado. Usando datos de ejemplo.");
            bsLista = bsDatosEjemplo();
            for (String[] bsFila : bsLista) {
                bsAnimarLoading();
                System.out.printf("%-6s | %-10s | %-6s | %-6s | %-10s | %-6s | %-6s | %s%n",
                    "100%",
                    bsFila.length > 0 ? bsFila[0] : "",
                    bsFila.length > 1 ? bsFila[1] : "",
                    bsFila.length > 2 ? bsFila[2] : "",
                    bsFila.length > 3 ? bsFila[3] : "",
                    bsFila.length > 4 ? bsFila[4] : "",
                    bsFila.length > 5 ? bsFila[5] : "",
                    bsFila.length > 6 ? bsFila[6] : ""
                );
            }
        } catch (IOException bsEx) {
            System.out.println("[!] Error leyendo archivo: " + bsEx.getMessage());
        }

        return bsLista;
    }

    // Animación de loading — último dígito 1 = impar → \l/-l
    static void bsAnimarLoading() {
        String[] bsFrames = {"\\", "l", "/", "-", "l"};
        for (int bsP = 0; bsP <= 100; bsP += 10) {
            String bsFrame = bsFrames[(bsP / 10) % bsFrames.length];
            System.out.print("\r" + bsFrame + " " + bsP + "%");
            try { Thread.sleep(60); } catch (InterruptedException ignored) {}
        }
        System.out.print("\r");
    }

    // Datos de ejemplo si no existe el CSV
    static List<String[]> bsDatosEjemplo() {
        List<String[]> bsD = new ArrayList<>();
        bsD.add(new String[]{"Coord-01","01-02","","","","","aaaa"});
        bsD.add(new String[]{"Coord-01","01-02","","","","","a"});
        bsD.add(new String[]{"Coord-00","","","","","","aa"});
        bsD.add(new String[]{"Coord-03","","","03-06","","","abc"});
        bsD.add(new String[]{"Coord-06","","","","04-08","","abcdttttt"});
        bsD.add(new String[]{"Coord-03","","","03-06","","","abc"});
        bsD.add(new String[]{"Coord-05","","","","","05-10","abcdttt"});
        bsD.add(new String[]{"Coord-09","01-02","","","","","ab"});
        return bsD;
    }

    // ── b. AUTÓMATA BOMB-31 — L = {abc, a+} sin estado muerto ─────────────
    //
    // Estados:
    //   q0 = inicial
    //   q1 = leí 'a' (rama abc)
    //   q2 = leí 'ab'
    //   q3 = leí 'abc'  ← ACEPTACIÓN (abc)
    //   q4 = leí al menos una 'a' ← ACEPTACIÓN (a+)
    //
    // Sin estado muerto: si el símbolo no tiene transición definida
    // desde el estado actual, el AFD simplemente no avanza (rechaza al final).
    //
    // Matriz de transición:
    //        a      b      c
    //  q0 → q1,q4   –      –
    //  q1 →  –     q2      –
    //  q2 →  –      –     q3
    //  q3 →  –      –      –
    //  q4 → q4      –      –
    //
    static boolean bsEvaluarBomba(String bsCadena) {
        if (bsCadena == null || bsCadena.trim().isEmpty()) return false;
        bsCadena = bsCadena.trim();

        // Probar rama abc: debe ser exactamente "abc"
        boolean bsEsAbc = bsEvaluarRamaAbc(bsCadena);

        // Probar rama a+: debe ser una o más 'a' solamente
        boolean bsEsAmas = bsEvaluarRamaAmas(bsCadena);

        return bsEsAbc || bsEsAmas;
    }

    // Rama abc: q0 -a-> q1 -b-> q2 -c-> q3(acepta)
    static boolean bsEvaluarRamaAbc(String bsCad) {
        int bsEstado = 0;
        for (int bsI = 0; bsI < bsCad.length(); bsI++) {
            char bsCh = bsCad.charAt(bsI);
            switch (bsEstado) {
                case 0: if (bsCh == 'a') bsEstado = 1; else return false; break;
                case 1: if (bsCh == 'b') bsEstado = 2; else return false; break;
                case 2: if (bsCh == 'c') bsEstado = 3; else return false; break;
                case 3: return false; // no acepta nada después de 'abc'
            }
        }
        return bsEstado == 3; // acepta solo si terminó en q3
    }

    // Rama a+: q0 -a-> q4(acepta) -a-> q4 (bucle)
    static boolean bsEvaluarRamaAmas(String bsCad) {
        if (bsCad.isEmpty()) return false;
        int bsEstado = 0;
        for (int bsI = 0; bsI < bsCad.length(); bsI++) {
            char bsCh = bsCad.charAt(bsI);
            switch (bsEstado) {
                case 0: if (bsCh == 'a') bsEstado = 4; else return false; break;
                case 4: if (bsCh == 'a') bsEstado = 4; else return false; break;
            }
        }
        return bsEstado == 4; // acepta si terminó en q4
    }

    // ── c. MOSTRAR COORDENADAS QUE EXPLOTA LA BOMBA ───────────────────────
    static void bsMostrarBomba(List<String[]> bsCoordenadas) {
        System.out.println("\n[+] " + bsBomba + " : COORDENADAS UCRANIANAS A DESTRUIR:");
        System.out.printf("%-12s | %s%n", "Geoposición", "Tipo Arsenal");
        System.out.println("-".repeat(35));

        boolean bsHuboExplosion = false;
        for (String[] bsFila : bsCoordenadas) {
            String bsGeo     = bsFila.length > 0 ? bsFila[0].trim() : "";
            String bsArsenal = bsFila.length > 6 ? bsFila[6].trim() : "";

            if (bsEvaluarBomba(bsArsenal)) {
                System.out.printf("%-12s | %s%n", bsGeo, bsArsenal);
                bsHuboExplosion = true;
            }
        }

        if (!bsHuboExplosion) {
            System.out.println("(ninguna coordenada reconocida por BOMB-31)");
        }
    }

    // ── FIRMA ─────────────────────────────────────────────────────────────
    static void bsFirma() {
        System.out.println();
        System.out.println("Basantes Sebastian.");
        System.out.println("Code is life, life is code");
    }
}