package UI.DMM;

import UI.Common.*;
import UI.Misc.*;

import Util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Beschreiben Sie hier die Klasse ButtonBar.
 * 
 * @author Stefan Hildebrand
 * @version 0.3.4 (redesign)
 */
public class DMMButtonBar extends JPanel
{
    private DMMGUI gui;

    private JIconButton Help, Info;
    
    public DMMButtonBar (DMMGUI gui)
    {
        super();
        this.gui = gui;
        this.setLayout(new BoxLayout (this, BoxLayout.LINE_AXIS)); //(new GridLayout (1, 0));
        
        initButtons();
        addActionListeners();
        addButtons();
    }

    
    private void initButtons()
    {
        Help = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("HelpIcon"), "Hilfe", true);
        Help.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("HelpIconClicked"));
        Info = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("InfoIcon"), "Info", true);
        Info.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("InfoIconClicked"));
    }
    
    private void addActionListeners ()
    {

        Help.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                //TODO
            }
        });
        Info.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                new InfoWindow();
            }
        });

    }
    
    private void addButtons ()
    {
        add(Help);
        add(Info);
    }
    
    public int getNumberOfIcons()
    {
        return 2;
    }
}
