package UI.Misc;

import Util.*;

import java.io.*;
import java.nio.file.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
/**
 * Write a description of class InfoWindow here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
public class InfoWindow extends JFrame
{
    public InfoWindow ()
    {
        super (Conf.getConf().getEntry ("version")  + "  -  Info");
        setLayout (new BorderLayout());
        add (new JLabel (Conf.getConf().getInfoText()), BorderLayout.CENTER);
        ImageIcon image =new ImageIcon (Util.iconPath() + Conf.getConf().getEntry ("Startbild")); 
        JLabel picLabel = new JLabel (new ImageIcon (image.getImage().getScaledInstance(300, 300, BufferedImage.SCALE_SMOOTH)));
        picLabel.setBorder (BorderFactory.createEmptyBorder(0, 28, 0, 0));
        add (picLabel, BorderLayout.LINE_START);
        pack();
        setLocationRelativeTo (null);
        setVisible (true);
    }
    
}
