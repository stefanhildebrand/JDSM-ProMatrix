package Util;

import java.io.*;
import SAR.*;
/**
 * Write a description of class Conf here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
public class Conf
{
    private String[] keys;
    private String[] entrys;
    
    private String[][] values;
    
    private File file;
    private String path;
    private boolean Testing = false;
    
    private BufferedReader breader;
    
    private static Conf config = null;
    public static Conf getConf ()
    {
        if (config == null)
        {
            config = new Conf (".conf");
        }
        return config;
    }
    
    public Conf (String path)
    {
        this.path = path;
        readConf(path);            
    }
    
    public void readConf (String path)
    {
        try
        {
            Testing = false;
            file = new File (path);
            breader = new BufferedReader (new FileReader (file));
            String zeile = null;
            int laenge = 0;
            int wlaenge = 0;
            //Erstes Durchsehen der .conf - hier können leicht später benötigte Werte (z.B. Array-Längen, ...) ermittelt werden
            while ((zeile = breader.readLine()) != null)// || zeile == "")
            {
                zeile = zeile.trim();//replaceAll(" ", "");
                if (zeile.startsWith ("val"))
                {
                    ++wlaenge;
                }
                else if (!zeile.startsWith("#") && !zeile.equals("") && !zeile.startsWith("val"))
                {
                    ++laenge;
                    if (zeile.toLowerCase().startsWith ("testing") || zeile.startsWith("debug"))
                    {
                        if (zeile.toLowerCase().endsWith("true") || zeile.toLowerCase().endsWith ("ein")||zeile.toLowerCase().endsWith("an")||zeile.toLowerCase().endsWith("ja"))
                        {
                            Testing = true;
                            System.out.println (zeile);
                        }
                    }
                }
            }
            if (Testing)
            {
                System.out.println ("int laenge = " + laenge + "\n*****************************");
                System.out.println ("int wlaenge = " + wlaenge + "\n***************************");
            }
            breader = new BufferedReader (new FileReader (file));
            keys = new String[laenge];
            entrys = new String [laenge];
        
            values = new String[wlaenge][2];
            
            zeile = null;
            int i = 0;
            int w = 0;
            while ((zeile = breader.readLine())!=null)// ||zeile == "")
            {
                if (Testing) System.out.println (zeile);
                    zeile = zeile.trim();//replaceAll(" ", "");
                if (zeile.startsWith ("val"))
                {
                    zeile = zeile.replaceAll ("val", "");
                    String[] line = zeile.split ("=");
                    values [w][0] = line[0].trim();
                    values[w][1] = line[1].trim();
                    ++w;
                }
                else
                {
                    if (!zeile.startsWith ("#") && !zeile.equals ("") && zeile.contains("="))// && !zeile.startsWith (""))
                    {
                        String[] line = zeile.split ("=");
                        keys[i] = line[0].trim();
                        entrys[i] = line[1].trim();
                        ++i;
                    }
                }
            }
        }
        catch (IOException Exc)
        {
            Exc.printStackTrace();
        }
        catch (ArrayIndexOutOfBoundsException AIOOBE)
        {
            AIOOBE.printStackTrace();
            standardConf();
        }
        if (isTesting())
        {
            configDump();
        }
    }
    
    //@Debug
    public void configDump()
    {
        System.err.println ("Config-Dump:");
        for (int i = 0; i < keys.length; ++i)
        {
            System.err.println (keys[i] + "\t --- \t" + entrys[i]);
        }
    }
    
    public void resetConf()
    {
        standardConf();
        writeConf();
    }
    
    public void standardConf()
    {
        
    }
    
    public void writeConf()
    {
        
    }
    
    public String getEntry (String key)
    {
        int index = Util.search (key, keys);
        if (index == -1)
        {
            if (Testing)
            System.out.println ("\n============================");
            System.out.println ("Error 01: empty Config-Entry");
            System.out.println (key);
            System.out.println ("\n============================");
            System.err.println ("\n============================");
            System.err.println ("Error 01: empty Config-Entry");
            System.err.println (key);
            new IllegalArgumentException().printStackTrace();
            System.err.println ("\n============================");
            return null;   
        }
        return entrys[index];
    }
    
    public String[][] getValues ()
    {
        return values;
    }
    
    public double getDoubleEntry (String key)
    {
        return Double.parseDouble(getEntry (key));
    }
    public int getIntEntry (String key)
    {
        return Integer.parseInt (getEntry (key));
    }
    public boolean getBooleanEntry (String key)
    {
        String entry = getEntry (key);
        switch (entry.toLowerCase())
        {
            case "true": return true;
            case "ja": return true;
            case "richtig": return true;
            
            default: return false;
        }
    }
    
    public boolean isTesting ()
    {
        return Testing;
    }
        
    
    public String getInfoText ()
    {
        try
        {
            return SAR.reload(getEntry ("versionInfoFile"));
        }
        catch (Exception Ex)
        {
            return getEntry ("version");
        }
    }
}
