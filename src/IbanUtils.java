import java.math.BigInteger;
import java.util.Map;
import java.util.Scanner;

public class IbanUtils {
    String IBAN;
    String IBANN;
    Map<String, Integer> ibanLengths = Map.of(
            "FR", 27,  // France
            "MA", 28,  // Maroc
            "DE", 22,  // Allemagne
            "ES", 24,  // Espagne
            "IT", 27  // Italie
    );
    String IBANS;
    String country;
    String check_key;
    String bank;
    String branch;
    String account;
    String RIB_key;
    Map<String, Map<String, Integer>> ibanStructure = Map.of(
            "FR", Map.of(
                    "check_key", 2,
                    "bank", 5,
                    "branch", 5,
                    "account", 11,
                    "RIB_key", 2
            ),
            "MA", Map.of(
                    "check_key", 2,
                    "bank", 3,
                    "branch", 5,
                    "account", 16,
                    "RIB_key", 0
            ),
            "DE", Map.of(
                    "check_key", 2,
                    "bank", 8,
                    "branch", 0,
                    "account", 10,
                    "RIB_key", 0
            ),
            "ES", Map.of(
                    "check_key", 2,
                    "bank", 4,
                    "branch", 4,
                    "account", 10,
                    "RIB_key", 2
            ),
            "IT", Map.of(
                    "check_key", 2,
                    "bank", 5,
                    "branch", 5,
                    "account", 12,
                    "RIB_key", 1
            )
    );

    // Structure des RIB pour les banques marocaines
    Map<String, Map<String, Integer>> marocBanks = Map.of(
            "BMCE", Map.of(
                    "check_key", 2,
                    "bank", 3,
                    "branch", 5,
                    "account", 16,
                    "RIB_key", 0
            ),
            "CIH", Map.of(
                    "check_key", 2,
                    "bank", 3,
                    "branch", 4,
                    "account", 17,
                    "RIB_key", 0
            )

    );


    public IbanUtils(String IBAN) {
        this.IBAN = IBAN;
        this.IBANN = "";
        this.IBANS = "";
        this.country = "";
        this.check_key = "";
        this.bank = "";
        this.account = "";
        this.RIB_key = "";
        this.branch = "";

    }

    public boolean validate(String IBAN) {

        // entrer un IBAN , effacer les espaces et mettez le en MAJUSCULES .

        if(IBAN.equals("")) {
            return false;
        }
        IBANN = IBAN.replaceAll("\\s+", "").toUpperCase();

        if(IBANN.length() < 15) {
            return false;
        }
        String countryCode = IBANN.substring(0, 2);
        if(!ibanLengths.containsKey(countryCode)) {
            return false;
        }
        if (!IBANN.matches("[A-Z0-9]+")) {
            return false;
        }
        String rearranged = IBANN.substring(4) + IBANN.substring(0, 4);
        StringBuilder numeric = new StringBuilder();
        for (char c : rearranged.toCharArray()) {
            if (Character.isDigit(c)) {
                numeric.append(c);
            }
            else {
                numeric.append(c - 'A' + 10);
            }
        }
        BigInteger bigInt = new BigInteger(numeric.toString());

        if (bigInt.mod(BigInteger.valueOf(97)).intValue() != 1) {
            return false;
        }

        return true;
    }
    public String getIBAN(String IBANN) {
        int length = IBANN.length();
        for (int i = 0; i < length; i += 4) {

            if (i + 4 < length) {
                IBANS += IBANN.substring(i, i + 4) + " ";
            } else {
                IBANS += IBANN.substring(i);
            }
        }
        return IBANS;
    }
    public void decodage(String IBANN) {

        country = IBANN.substring(0, 2);
        System.out.println("Pays : " + country);

        Map<String, Integer> structure = ibanStructure.get(country);

        // 🔹 Cas spécial pour le Maroc
        if (country.equals("MA")) {
            Scanner sc = new Scanner(System.in);
            System.out.print("Entrez le type de banque (BMCE ou CIH) : ");
            String bankType = sc.nextLine().trim().toUpperCase();

            // Remplacer la structure selon la banque choisie
            if (bankType.equals("BMCE")) {
                structure = Map.of(
                        "check_key", 2,
                        "bank", 3,
                        "branch", 5,
                        "account", 16,
                        "RIB_key", 0
                );
            } else if (bankType.equals("CIH")) {
                structure = Map.of(
                        "check_key", 2,
                        "bank", 3,
                        "branch", 4,
                        "account", 17,
                        "RIB_key", 0
                );
            } else {
                System.out.println("❌ Banque non reconnue. Utilisez BMCE ou CIH.");
                return; // On sort de la méthode
            }
        }

        // 🔹 Décodage étape par étape
        int index = 2;
        int len;

        len = structure.get("check_key");
        check_key = IBANN.substring(index, index + len);
        index += len;

        len = structure.get("bank");
        bank = IBANN.substring(index, index + len);
        index += len;

        len = structure.get("branch");
        branch = IBANN.substring(index, index + len);
        index += len;

        len = structure.get("account");
        account = IBANN.substring(index, index + len);
        index += len;

        len = structure.get("RIB_key");
        RIB_key = IBANN.substring(index, index + len);
        index += len;

        // 🔹 Affichage final
        System.out.println("- Pays: " + country);
        System.out.println("- Clé Contrôle : " + check_key);
        System.out.println("- Code Banque : " + bank);
        System.out.println("- Code Guichet : " + branch);
        System.out.println("- Compte : " + account);
        System.out.println("- Clé RIB : " + RIB_key);
    }

}
