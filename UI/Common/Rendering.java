package UI.Common;

import Datastructure.*;
import Util.*;

import java.awt.*;

/**
 * Beschreiben Sie hier die Klasse Rendering.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class Rendering
{
    public static Color getForegroundColor (MatrixEntry val)
    {
        if (val.getValue() > (double) (Conf.getConf().getDoubleEntry ("maxRel")) || val.getValue() < 0)
        {
            return (Color.decode ("#" + Conf.getConf().getEntry ("errorTextColor")));
        }
        else
        {
            return Util.foregroundColorToBackground(getBackgroundColor (val));
        }
    }
    
    public static Color getForegroundColor (MatrixEntry val, int row, int column)
    {
        if (val.getValue() > (double) (Conf.getConf().getDoubleEntry ("maxRel")) || val.getValue() < 0)
        {
            return (Color.decode ("#" + Conf.getConf().getEntry ("errorTextColor")));
        }
        else
        {
            if (row == column)
            {
                if ((new Double(val.getValue())).equals (Conf.getConf().getDoubleEntry ("maxRel")))
                {
                    return (Color.decode ("#" + Conf.getConf().getEntry("textColor")));
                }
                else
                {
                    return (Color.decode ("#" + Conf.getConf().getEntry ("errorTextColor")));
                }
            }
            else
            {
                return Util.foregroundColorToBackground(getBackgroundColor (val));
            }
        }
    }

    public static Color getBackgroundColor (MatrixEntry val)
    {
        return getBackgroundColor (val.getValue());
    }
    
    public static Color getBackgroundColor (MatrixEntry val, int row, int column)
    {
        if (row == column)
        {
            if ((new Double(val.getValue())).equals (Conf.getConf().getDoubleEntry ("maxRel")))
            {
                return (Color.decode ("#" + Conf.getConf().getEntry("diagColor")));
            }
            else
            {
                return (Color.decode ("#" + Conf.getConf().getEntry ("errorBackgroundColor")));
            }
        }
        else
        {
            return getBackgroundColor (val);
        }
    }

    public static Color getBackgroundColor (double val)
    {
        if (val > (double) (Conf.getConf().getDoubleEntry ("maxRel")) || val < 0)
        {
            return(Color.decode ("#" + Conf.getConf().getEntry ("errorBackgroundColor")));
        }
        else
        {
            return(Util.colorFromValue(Conf.getConf().getValues(), val));
        }
    }

    public static String verticalText (String text)
    {
        StringBuffer vert = new StringBuffer();
        vert.append("<html>");
        String br = "<br>";
        String[] letters = text.split("");
        for (String letter : letters)
        {
            vert.append (letter);
            vert.append (br);
        }
        vert.append ("</html>");
        return vert.toString();
    }
}
