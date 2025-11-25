package utils;

import java.util.Scanner;

public class InputHelper {
    private static final Scanner sc = new Scanner(System.in);

    public static String texto(String label){
        System.out.print(label + ": ");
        return sc.nextLine().trim();
    }

    public static int entero(String label){
        System.out.print(label + ": ");
        return Integer.parseInt(sc.nextLine().trim());
    }

    public static boolean esISBN(String isbn) {
        isbn = isbn.replace("-", "").replace(" ", "");

        return  esISBN13(isbn);
    }


    private static boolean esISBN13(String isbn) {
        if (!isbn.matches("\\d{13}")) return false;

        int suma = 0;
        for (int i = 0; i < 12; i++) {
            int digito = isbn.charAt(i) - '0';
            suma += (i % 2 == 0 ? digito : digito * 3);
        }

        int verificador = 10 - (suma % 10);
        if (verificador == 10) verificador = 0;

        return verificador == (isbn.charAt(12) - '0');
    }

    public static boolean esCedulaValida(String cedula) {
        return cedula.matches("\\d{9}");
    }


}
