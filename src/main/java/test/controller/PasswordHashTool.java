package test.controller;

/** Utilitaire ponctuel pour produire le hash PBKDF2 d'un compte initial. */
public final class PasswordHashTool {
    private PasswordHashTool() { }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: PasswordHashTool <mot-de-passe-d-au-moins-8-caracteres>");
            System.exit(1);
        }
        System.out.println(PasswordUtil.hash(args[0]));
    }
}
