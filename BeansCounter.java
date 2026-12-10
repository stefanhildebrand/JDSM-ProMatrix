import java.io.*;
import java.util.*;


import javax.swing.*;
import java.awt.event.*;
import java.awt.*;
import java.util.*;


/**
 * Beschreiben Sie hier die Klasse BeansCounter.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class BeansCounter
{
    static int fileCount;
    
    public static ArrayList<File> getFileList (File dir)
    {
        ArrayList<File> fileList = new ArrayList<File> ();
        
        if (dir != null && dir.isDirectory())
        {
            File[] dirFiles = dir.listFiles();
            for (int i = 0; i < dirFiles.length; ++i)
            {
                if (dirFiles[i] != null)
                {
                    if (dirFiles[i].isDirectory())
                    {
                        fileList.addAll (getFileList(dirFiles[i]));
                    }
                    else
                    {
                        fileList.add (dirFiles[i]);
                    }
                }
            }
        }
        return fileList;
    }
    
    public static int getLinesCount (File file) throws IOException
    {
        if (file == null || file.isDirectory())
            return -1;
            
            
        BufferedReader breader = new BufferedReader (new FileReader (file));
        String zeile = null;
        int laenge = 0;
        while ((zeile = breader.readLine()) != null)// || zeile == "")
        {
            ++laenge;
        }
        return laenge;
    }
    
    public static long getDirectoryLinesCount (File dir, String fileType) throws IOException
    {
        long linesCount = 0;
        File[] fileList = getFileList (dir).toArray (new File[0]);
        for (int i = 0; i < fileList.length; ++i)
        {
            if (fileList[i].getName().endsWith (fileType))
            {
                ++fileCount;
                linesCount += getLinesCount (fileList[i]);
            }
        }
        return linesCount;
    }
    
    
    public static void main (String[] args) throws IOException
    {
        File dir = new File (".");
        String fileType = ".java";
        System.out.println (getDirectoryLinesCount (dir, fileType) + "  Zeilen in " + fileCount + " Dateien");
    }
}
