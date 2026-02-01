public class Main
{
    public static void main(String[] args)
    {
        Operacje operacje = new Operacje();
        Thread pisarz = new Thread(() -> {
            operacje.watekPisarza();
        });
        Thread czytelnik = new Thread(() -> {
            operacje.watekCzytelnika();
        });

        System.out.println("Start programu. Pisarz i Czytelnik rozpoczynają pracę.");

        pisarz.start();
        czytelnik.start();
        try
        {
            pisarz.join();
            czytelnik.join();
        }
        catch (InterruptedException e)
        {
            e.printStackTrace();
        }

        System.out.println("Koniec programu.");
    }
}