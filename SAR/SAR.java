package SAR;

import java.io.*;
import java.util.*;

import Util.*;

/**
 * Save And Reload
 * Diese Klasse kümmert sich um das Speichern und Laden aller Arten angeforderten Inhalts.
 * 
 * @author Stefan Hildebrand 
 * @version 0.2
 */
public class SAR
{
    public static File save (File file, String content) throws IOException
    {
        FileWriter writer = new FileWriter (file);
        writer.write (content);
        writer.flush();
        writer.close(); 
        return file;
    }
    public static File save (String path, String content) throws IOException
    {
        return save (new File (path), content);
    }
    public static File save (File file, String[] content) throws IOException
    {
        FileWriter writer = new FileWriter (file);
        BufferedWriter bwriter = new BufferedWriter (writer);
        for (int i = 0; i < content.length; ++i)
        {
            bwriter.write (content[i]);
            bwriter.write ("\r\n");
        }
        bwriter.flush();
        bwriter.close();
        return file;
    }
    public static File save (String path, String[] content) throws IOException
    {
        return save (new File(path), content);
    }

    
    public static File save (File file, String content, boolean append) throws IOException
    {
        FileWriter writer = new FileWriter (file, append);
        writer.write (content);
        writer.flush();
        writer.close();
        return file;
    }
    public static File save (String path, String content, boolean append) throws IOException
    {
        return save (new File (path), content, append);
    }
    public static File save (File file, String[] content, boolean append) throws IOException
    {
        FileWriter writer = new FileWriter (file, append);
        BufferedWriter bwriter = new BufferedWriter (writer);
        for (int i = 0; i < content.length; ++i)
        {
            bwriter.write (content[i]);
            bwriter.write ("\r\n");
        }
        bwriter.flush();
        bwriter.close();
        return file;
    }
    public static File save (String path, String[] content, boolean append) throws IOException
    {
        return save (new File(path), content, append);
    }
    
    
    public static String reload (String path) throws IOException
    {
        return reload (new File (path));
    }
    public static String reload (File file) throws IOException
    {
            BufferedReader breader = new BufferedReader (new FileReader (file));
            StringBuffer content = new StringBuffer();
            String zeile = null;

            while ((zeile = breader.readLine())!=null)
            {
                    content.append (zeile);
            }
            
            return content.toString();
    }
    
    public static String[] open (File file) throws IOException
    {
        return open (file, true);
    }
    
    public static String[] open (File file, boolean decode) throws IOException
    {
        BufferedReader breader = new BufferedReader (new FileReader (file));
        ArrayList <String> content = new ArrayList <String>();
        
        String zeile = null;
        
        while ((zeile = breader.readLine())!=null)
        {
            content.add (zeile);
        }

        return content.toArray (new String[0]);
    }
    
    public static String[] csvSplit (String content, char separator)
    {
        ArrayList <String> output = new ArrayList <String>();
        
        char[] charCont = content.toCharArray();
        
        ArrayList <Character> buffer = new ArrayList <Character>();
        
        for (int i = 0; i < charCont.length; ++i)
        {
            if (charCont[i] != separator)
            {
                buffer.add (charCont[i]);
            }
            else
            {
                Character[] buffered = buffer.toArray (new Character[0]);
                StringBuilder outBuf = new StringBuilder();
                for (Character charry : buffered)
                {
                    outBuf.append(charry);
                }
                output.add (outBuf.toString());
                buffer = new ArrayList <Character>();
            }
        }
        if (charCont[charCont.length -1]==separator)
        {
            output.add ("");
        }
        else
        {
            Character[] buffered = buffer.toArray (new Character[0]);
                StringBuilder outBuf = new StringBuilder();
                for (Character charry : buffered)
                {
                    outBuf.append(charry);
                }
                output.add (outBuf.toString());
        }
        return output.toArray (new String[0]);
    }
}
