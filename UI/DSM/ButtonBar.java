package UI.DSM;

import UI.Common.*;
import UI.Misc.*;

import Util.*;

import javax.swing.*;
import java.awt.event.*;

/**
 * Beschreiben Sie hier die Klasse ButtonBar.
 * 
 * @author Stefan Hildebrand
 * @version 0.3.4 (redesign)
 */
public class ButtonBar extends JPanel
{
    private DSMGUI DSMGUI;

    private JIconButton AddElem, SwapElem, RemoveElem, EvalMatrix, ClusterMatrix, SequenceMatrix;
    private JIconButton Help, Info;
    
    public ButtonBar (DSMGUI DSMGUI)
    {
        super();
        this.DSMGUI = DSMGUI;
        this.setLayout(new BoxLayout (this, BoxLayout.LINE_AXIS)); //(new GridLayout (1, 0));
        
        initButtons();
        addActionListeners();
        addButtons();
    }

    
    private void initButtons()
    {
        AddElem = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("AddElemIcon"), "Element hinzufügen", true);
        AddElem.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("AddElemIconClicked"));
        SwapElem = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("SwapElemIcon"), "Elemente vertauschen", true);
        SwapElem.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("SwapElemIconClicked"));
        RemoveElem = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("RemoveElemIcon"), "Element entfernen", true);
        RemoveElem.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("RemoveElemIconClicked"));
        EvalMatrix = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("EvalMatrixIcon"), "Matrix bewerten", true);
        EvalMatrix.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("EvalMatrixIconClicked"));
        ClusterMatrix = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("ClusterMatrixIcon"), "Matrix clustern", true);
        ClusterMatrix.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("ClusterMatrixIconClicked"));
        SequenceMatrix = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("SequenceMatrixIcon"), "Matrix sequencen", true);
        SequenceMatrix.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("SequenceMatrixIconClicked"));

        Help = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("HelpIcon"), "Hilfe", true);
        Help.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("HelpIconClicked"));
        Info = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("InfoIcon"), "Info", true);
        Info.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("InfoIconClicked"));
    }
    
    private void addActionListeners ()
    {
        AddElem.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                DSMGUI.addElem();
            }
        });
        SwapElem.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                DSMGUI.swapElem();
            }
        });{ }
        RemoveElem.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                DSMGUI.removeElem();
            }
        });

        EvalMatrix.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                DSMGUI.getCosts();
            }
        });
        ClusterMatrix.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                DSMGUI.cluster();
            }
        });
        SequenceMatrix.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                DSMGUI.sequence();
            }
        });

        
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
        add(AddElem);
        add(SwapElem);
        add(RemoveElem);
        add (new JSeparator (SwingConstants.VERTICAL));
        add(ClusterMatrix);
        add (SequenceMatrix);
        add (new JSeparator (SwingConstants.VERTICAL));
        add(Help);
        add(Info);
    }
    
    public int getNumberOfIcons()
    {
        return 7;
    }
}
