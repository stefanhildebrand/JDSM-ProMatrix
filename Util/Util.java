package Util;

import Datastructure.*;
import Datastructure.DSMAlgo.DSMCluster;

import java.awt.*;

/**
 * Write a description of class Util here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
public class Util
{
    public static int search (String keyword, String[] xray)
    {
        for (int i = 0; i < xray.length; ++i)
        {
            if (keyword.equals (xray[i])) return i;
        }
        return -1;
    }
    
    public static String[] arrayCopy (String[] array)
    {
        if (array == null) return null;
        String[] ret = new String [array.length];
        for (int i = 0; i < array.length; ++i)
        {
            ret[i] = array[i];
        }
        return ret;
    }
    

    public static boolean contains (MatrixElement[] list, MatrixElement elem)
    {
        for (int i = 0; i < list.length; ++i)
        {
            if (list[i] != null)
            {
                if (list[i].getName().equals(elem.getName())) return true;
            }
        }
        return false;
    }
    
    public static int searchInd (MatrixElement[] elements, MatrixElement elem)
    {
        if (elem == null)
        {
            new Exception ("elem == null").printStackTrace();
        }
        for (int i = 0; i < elements.length; ++i)
        {
            try 
            {
                if (elements[i].getName().equals(elem.getName())) return i;
            }
        
            catch (Exception Exc)
            {
                System.out.println (i + "\n" + elements.length);
                System.out.println (elem.getName());
                System.out.println (elements[i].getName());
            }
        }
        return -1;
    }
    
    public static int firstNullEntry (DSMCluster[] cluster)
    {
        for (int i = 0; i < cluster.length; ++i)
        {
            if (cluster[i] == null)
            {
                return i;
            }
        }
        return -1;
    }
    
    public static int contains (DSMCluster[] cluster, String ID)
    {
        for (int i = 0; i < cluster.length; ++i)
        {
            if (cluster[i] != null)
            {
                if (cluster[i].getID().equals (ID)) return i;
            }
        }
        return -1;
    }
    
    
    public static Color colorFromIndex (String[][] values, int index)
    {
        return Color.decode ("#" + values[index][1]);
    }
    
    public static int indexFromValue (String[][] values, double value)
    {
        if (new Double (value).equals(Conf.getConf().getDoubleEntry("defRel")))
        {
            return Conf.getConf().getIntEntry("defRel");
        }
        values = sortByDoubleName (values);
        for (int i = 0; i < values.length; ++i)
        {
            double curVal = Double.parseDouble(values[i][0]);
            if (curVal >= value)
            {
                return i;
            }
        }
        return -1;
    }
    
    public static Color colorFromValue (String[][] values, double value)
    {  
        values = sortByDoubleName (values);
        for (int i = 0; i < values.length; ++i)
        {
            double curVal = Double.parseDouble(values[i][0]);
            if (curVal >= value)
            {
                return Color.decode ("#" + values[i][1]);
            }
        }
        return Color.decode ("#" + "D0D0D0");
    }
    
    public static Color foregroundColorToBackground (Color background)
    {
        int r = background.getRed();
        int g = background.getGreen();
        int b = background.getBlue();
        
        double rFactor = Conf.getConf().getDoubleEntry("rFactor");
        double gFactor = Conf.getConf().getDoubleEntry("gFactor");
        double bFactor = Conf.getConf().getDoubleEntry("bFactor");
        
        int rgbLightThreshold = Conf.getConf().getIntEntry("rgbLightThreshold");
        
        double rgbSum = rFactor*r + gFactor*g + bFactor*b;
        
        if ((int) rgbSum > rgbLightThreshold) //Helle Hintergrundfarbe
        {
            return Color.decode ("#" + Conf.getConf().getEntry("textColor"));
        }
        return Color.decode ("#" + Conf.getConf().getEntry ("darkTextColor"));
    }
    
    public static String[][] sortByDoubleName (String[][] values)
    {
        for (int i = 0; i < values.length; ++i)
        {
            for (int j = 0; j < values.length-1; ++j)
            {
                if (Double.parseDouble (values[j][0]) > Double.parseDouble(values[j+1][0]))
                {
                    String[] temp = values[j];
                    values[j] = values[j+1];
                    values[j+1] = temp;
                }
            }
        }
        return values;
    }
    
    public static String iconPath ()
    {
        return Conf.getConf().getEntry("IconPath") + System.getProperty("file.separator");
    }
}
