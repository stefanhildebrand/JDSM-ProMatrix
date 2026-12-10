package UI.Common;

import Util.*;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.awt.image.*;

/**
 * Beschreiben Sie hier die Klasse JIconButton.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class JIconButton extends JButton
{
    public JIconButton (String file)
    {
        super ();
        setIcon (new ImageIcon(new ImageIcon (file).getImage().getScaledInstance(Conf.getConf().getIntEntry("IconSize"), Conf.getConf().getIntEntry("IconSize"), Image.SCALE_SMOOTH)));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted (false);
    }
    
    public JIconButton (String file, String text, boolean tileVertically)
    {
        this (file);
        setText(text);
        if (tileVertically)
        {
            setVerticalTextPosition(SwingConstants.BOTTOM);
            setHorizontalTextPosition(SwingConstants.CENTER);
        }
        else
        {
            setVerticalTextPosition(SwingConstants.CENTER);
            setHorizontalTextPosition(SwingConstants.RIGHT);
        }
    }
    
    public void setPressedIcon (String path)
    {
        //this.setPressedIcon (new ImageIcon (path));
        this.setPressedIcon (new ImageIcon(new ImageIcon (path).getImage().getScaledInstance(Conf.getConf().getIntEntry("IconSize"), Conf.getConf().getIntEntry("IconSize"), Image.SCALE_SMOOTH)));
    }
}