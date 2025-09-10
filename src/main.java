import java.util.Scanner;

public class main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== VALIDATEUR IBAN ===");
        System.out.print("Entrez un IBAN : ");
        String iban = scanner.nextLine();
        IbanUtils ISBN = new IbanUtils(iban);

        if (ISBN.validate(iban)) {
            System.out.println("1) ✅ IBAN VALIDE");
            System.out.print("2) L'IBAN : ");
            System.out.println(ISBN.getIBAN(ISBN.IBANN));
            System.out.println("3) Décodage : ");
            ISBN.decodage(ISBN.IBANN);
        } else {
            System.out.println("❌ IBAN INVALIDE");
        }

        scanner.close();
    }
}
