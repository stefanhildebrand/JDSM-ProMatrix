package UI.MDM;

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
 * @version seit 0.6
 */
public class ButtonBar extends JPanel implements ProjectManager.ProjectActivationListener
{
    private MDMGUI gui;
    private ProjectManager pManager;
    
    private JIconButton New, Save, Open, VersionSave;
    private JIconButton AddElem, SwapElem, RemoveElem, ResetMatrix;
    private JIconButton PrintConsole;
    private JIconButton Help, Info;
    
    public ButtonBar (MDMGUI gui, ProjectManager pManager)
    {
        super();
        this.gui = gui;
        this.pManager = pManager;
        
        
        this.setLayout(new BoxLayout (this, BoxLayout.LINE_AXIS)); //(new GridLayout (1, 0));
        
        initButtons();
        addActionListeners();
        addButtons();
        
        pManager.addProjectActivationListener(this);
    }
    
    private void initButtons()
    {
        New = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("NewIcon"), "Neues Projekt anlegen", true);
        New.setPressedIcon(Util.iconPath() + Conf.getConf().getEntry ("NewIconClicked"));
        New.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                gui.newProject();
            }
        });
                
        VersionSave = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("VersionSaveIcon"), "<html>Projekt als neue<br>Version speichern</html>", true);
        VersionSave.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("VersionSaveIconClicked"));
        Save = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("SaveIcon"), "Projekt speichern", true);
        Save.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("SaveIconClicked"));
        Open = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("OpenIcon"), "Projekt öffnen", true);
        Open.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("OpenIconClicked"));
        
        AddElem = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("AddElemIcon"), "Domäne hinzufügen", true);
        AddElem.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("AddElemIconClicked"));
        SwapElem = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("SwapElemIcon"), "Domänen vertauschen", true);
        SwapElem.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("SwapElemIconClicked"));
        RemoveElem = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("RemoveElemIcon"), "Domäne entfernen", true);
        RemoveElem.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("RemoveElemIconClicked"));
        ResetMatrix = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("ResetMatrixIcon"), "Projekt zurücksetzen", true);
        ResetMatrix.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("ResetMatrixIconClicked"));
        
        PrintConsole = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("PrintConsoleIcon"), "Auf Konsole ausgeben", true);
        PrintConsole.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("PrintConsoleIconClicked"));
        
        Help = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("HelpIcon"), "Hilfe", true);
        Help.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("HelpIconClicked"));
        Info = new JIconButton (Util.iconPath() + Conf.getConf().getEntry ("InfoIcon"), "Info", true);
        Info.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("InfoIconClicked"));
    }
    
    public void projectActivated (boolean activated)
    {
        Save.setEnabled(activated);
        //Open.setEnabled (activated);
        VersionSave.setEnabled (activated);
        
        AddElem.setEnabled (activated);
        SwapElem.setEnabled (activated);
        RemoveElem.setEnabled (activated);
        ResetMatrix.setEnabled (activated);
        
        PrintConsole.setEnabled (activated);        
    }
    
    private void addActionListeners ()
    {
        AddElem.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                gui.addDomain();
            }
        });
        SwapElem.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                gui.swapElem();
            }
        });{ }
        RemoveElem.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                gui.removeElem();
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
        
        Save.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                gui.saveProject();
            }
        });
        Open.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                gui.openProject();
            }
        });
    }
    
    private void addButtons ()
    {
        add (New);
        //add (new JSeparator (SwingConstants.VERTICAL));
        add (Open);
        add(Save);
        add (VersionSave);
        add (new JSeparator (SwingConstants.VERTICAL));
        //add (Box.createHorizontalGlue());
        add(AddElem);
        add(SwapElem);
        add(RemoveElem);
        add(ResetMatrix);
        //add(EvalMatrix);
        add (Box.createHorizontalGlue());
        add (new JSeparator (SwingConstants.VERTICAL));
        add (Box.createHorizontalGlue());
        add(PrintConsole);
        //add(RandomMatrix);
        add (new JSeparator (SwingConstants.VERTICAL));
        add(Help);
        add(Info);
    }
    
    public int getNumberOfIcons()
    {
        return 7;
    }
}
