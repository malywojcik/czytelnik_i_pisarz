import java.io.*;
import java.util.Scanner;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Operacje
{
    private final Lock lock = new ReentrantLock();
    private final Condition dataReady = lock.newCondition();
    private final Condition spaceAvailable = lock.newCondition();
    private boolean hasNewData = false;
    private final String FILE_NAME = "file.txt";

    public void watekPisarza()
    {
        Scanner keyboard = new Scanner(System.in);
        try
        {
            while (true)
            {
                lock.lock();
                try
                {
                    while (hasNewData)
                    {
                        spaceAvailable.await();
                    }
                    System.out.print("[Pisarz] Wpisz tekst (lub 'koniec' aby wyjść): ");
                    String text = keyboard.nextLine();
                    try (PrintWriter writer = new PrintWriter(FILE_NAME))
                    {
                        writer.println(text);
                    } catch (FileNotFoundException e)
                    {
                        e.printStackTrace();
                    }
                    hasNewData = true;
                    dataReady.signal();
                    if ("koniec".equalsIgnoreCase(text))
                    {
                        break;
                    }
                }
                finally
                {
                    lock.unlock();
                }
            }
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }

    public void watekCzytelnika()
    {
        try
        {
            while (true)
            {
                lock.lock();
                try
                {
                    while (!hasNewData)
                    {
                        dataReady.await();
                    }
                    String line = "";
                    try (Scanner fileScanner = new Scanner(new File(FILE_NAME)))
                    {
                        if (fileScanner.hasNextLine())
                        {
                            line = fileScanner.nextLine();
                            System.out.println("[Czytelnik] Odczytano z pliku: " + line);
                        }
                    }
                    catch (FileNotFoundException e)
                    {
                        System.out.println("[Czytelnik] Błąd: Brak pliku.");
                    }
                    hasNewData = false;
                    spaceAvailable.signal();
                    if ("koniec".equalsIgnoreCase(line))
                    {
                        break;
                    }
                }
                finally
                {
                    lock.unlock();
                }
            }
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }
}