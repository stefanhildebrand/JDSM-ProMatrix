package UI.MDM;

import UI.Common.*;
import UI.Misc.*;

import Datastructure.*;
import Util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import javax.swing.border.*;
import java.awt.geom.*;

import java.io.*;
import java.util.*;
import java.nio.file.*;
/**
 * Write a description of class GUI here.
 * 
 * @author Stefan Hildebrand
 * @version seit 0.6
 */
public class MDMGUI extends JFrame
{
    private ProjectManager pManager;

    RenderEngine rEngine;

    JMenuBar Menue;
    JMenu Datei;
    JMenu Bearbeiten;
    JMenu Extras;
    JMenu Hilfe;

    JMenuItem NewProject;
    JMenuItem Beenden;
    JMenuItem Oeffnen;
    JMenuItem SaveProject;
    JMenuItem SaveAsProject;
    JMenuItem VersionSaveProject;

    JMenuItem AddElem;
    JMenuItem SwapElem;
    JMenuItem RemoveElem;
    JMenuItem ResetProject;
    JMenuItem ListElements;

    //JMenuItem PrintMatrix;

    JMenuItem Dokumentation;
    JMenuItem Info;

    JScrollPane buttonScroller;

    JPanel WorkingPane;
    ElementPanelInterface elementPanel;

    public MDMGUI (String title)
    {
        super (title);
        this.setIconImage(new ImageIcon(Util.iconPath() + Conf.getConf().getEntry ("Icon")).getImage());

        this.pManager = new ProjectManager (this);

        this.rEngine = new RenderEngine (pManager, this);

        this.setLayout (new BorderLayout());
        setMenuBar();

        ButtonBar guiButtonBar = new ButtonBar(this, pManager);
        buttonScroller = new JScrollPane(guiButtonBar);

        guiButtonBar.setPreferredSize(new Dimension(Conf.getConf().getIntEntry("IconPanelWidth")*guiButtonBar.getNumberOfIcons(),Conf.getConf().getIntEntry("IconPanelHeight")+10));
        guiButtonBar.setMinimumSize(new Dimension(Conf.getConf().getIntEntry("IconPanelWidth")*guiButtonBar.getNumberOfIcons(),Conf.getConf().getIntEntry("IconPanelHeight")));
        buttonScroller.setMinimumSize(new Dimension(300,Conf.getConf().getIntEntry("IconPanelHeight")));
        buttonScroller.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        add (buttonScroller, BorderLayout.PAGE_START);

        WorkingPane = new JPanel();
        WorkingPane.setLayout (new BorderLayout());//(new BoxLayout (WorkingPane, BoxLayout.LINE_AXIS));
        WorkingPane.add (rEngine, BorderLayout.CENTER);
        add (WorkingPane, BorderLayout.CENTER);

        setExtendedState(Frame.MAXIMIZED_BOTH);

        setDefaultCloseOperation (JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener (new WindowListener ()
            {
                public void windowOpened (WindowEvent e)
                {}

                public void windowClosing (WindowEvent e)
                {
                    int input = JOptionPane.showConfirmDialog(null, "Wirklich beenden?");
                    // 0=yes, 1=no, 2=cancel
                    if (input == 0) {
                        System.exit(0);
                    }
                }

                public void windowClosed (WindowEvent e) {}

                public void windowIconified (WindowEvent e) {}

                public void windowDeiconified (WindowEvent e) {}

                public void windowActivated (WindowEvent e) {}

                public void windowDeactivated (WindowEvent e) {}
            });

        pack();
        this.setVisible(true);
    }

    private void setMenuBar()
    {
        Menue = new JMenuBar ();
        Datei = new JMenu ("Datei");
        Bearbeiten = new JMenu ("Bearbeiten");
        Extras = new JMenu ("Extras");
        Hilfe = new JMenu ("Hilfe");

        Beenden = new JMenuItem ("Beenden");
        Beenden.setAccelerator (KeyStroke.getKeyStroke ('Q', InputEvent.CTRL_DOWN_MASK));
        Beenden.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    pManager.exit();
                }
            });

        NewProject = new JMenuItem ("Neu...");
        NewProject.setAccelerator (KeyStroke.getKeyStroke ('N', InputEvent.CTRL_DOWN_MASK));
        NewProject.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    newProject();
                }
            });

        SaveProject = new JMenuItem ("Projekt speichern");
        SaveProject.setAccelerator (KeyStroke.getKeyStroke ('S', InputEvent.CTRL_DOWN_MASK));
        SaveProject.addActionListener (new ActionListener ()
            {        
                public void actionPerformed (ActionEvent e)
                {
                    pManager.saveProject();
                }
            });

        SaveAsProject = new JMenuItem ("Projekt speichern unter...");
        SaveAsProject.setAccelerator(KeyStroke.getKeyStroke ("control shift S"));
        SaveAsProject.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    saveAsProject();
                }
            });

        VersionSaveProject = new JMenuItem ("Projekt als neue Version speichern");
        VersionSaveProject.setAccelerator(KeyStroke.getKeyStroke ("shift alt S"));
        VersionSaveProject.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    pManager.VersionSaveProject();
                }
            });


        Oeffnen = new JMenuItem ("Öffnen...");
        Oeffnen.setAccelerator (KeyStroke.getKeyStroke ('O', InputEvent.CTRL_DOWN_MASK));
        Oeffnen.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    openProject();
                }
            });

        AddElem = new JMenuItem ("Domäne hinzufügen");
        AddElem.setAccelerator (KeyStroke.getKeyStroke ('A', InputEvent.CTRL_DOWN_MASK));
        AddElem.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    addDomain();
                }
            });

        SwapElem = new JMenuItem ("Domänen vertauschen");
        SwapElem.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    pManager.swapDomains();
                }
            });

        RemoveElem = new JMenuItem ("Domäne löschen");
        RemoveElem.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    pManager.removeDomain();
                }
            });

        ResetProject = new JMenuItem ("Projekt zurücksetzen");
        ResetProject.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    pManager.resetProject();
                }
            });

        ListElements = new JMenuItem ("Elemente auflisten...");
        ListElements.setAccelerator (KeyStroke.getKeyStroke ('L', InputEvent.CTRL_DOWN_MASK));
        ListElements.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    //Core.listElements();
                }
            });
        Dokumentation = new JMenuItem ("Hilfe");
        Info = new JMenuItem ("Info");
        Info.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    //TODO
                    
                    new InfoWindow();
                }
            });

        Menue.add (Datei);
        Menue.add (Bearbeiten);
        Menue.add (Extras);
        Menue.add (Hilfe);

        Datei.add (NewProject);
        Datei.add (Oeffnen);
        Datei.add (SaveProject);
        Datei.add (SaveAsProject);
        Datei.add (VersionSaveProject);
        Datei.addSeparator();
        Datei.add (Beenden);

        Bearbeiten.add (AddElem);
        Bearbeiten.add (SwapElem);
        Bearbeiten.add (RemoveElem);
        Bearbeiten.addSeparator();

        Extras.add (ListElements);

        Hilfe.add (Dokumentation);
        Hilfe.add (Info);

        this.setJMenuBar (Menue);
    }

    public void newProject ()
    {
        String path = System.getProperty ("user.home");
        JFileChooser chooser = new JFileChooser (path);
        chooser.setDialogType (JFileChooser.SAVE_DIALOG);
        chooser.setDialogTitle ("Projekt anlegen als...");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new MDMFileFilter());
        chooser.addChoosableFileFilter (new MDMFileFilter());
        chooser.setVisible(true);

        int result = chooser.showSaveDialog (new JFrame());
        chooser.setVisible (false);
        if (result == JFileChooser.APPROVE_OPTION)
        {
            path = chooser.getSelectedFile().toString();
            if (!path.endsWith (Conf.getConf().getEntry ("MDMFileEnding")))
            {
                MDMFileFilter chosenFilter = (MDMFileFilter) (chooser.getFileFilter());
                path = path + chosenFilter.getEnding();
            }

            if (!(new File (path).exists()))
            {
                pManager.newProject(new File(path).toPath());
            }
            else
            {
                JOptionPane.showMessageDialog (new JFrame ("Datei überschreiben verboten"), "Die Datei " 
                    + new File (path).getName() + " existiert bereits. Speichern unter diesem Namen ist nicht mehr möglich.");
                newProject();
            }
        }
    }

    public void saveProject() {
        pManager.saveProject();
    }

    public void saveAsProject ()
    {
        String path = System.getProperty ("user.home");
        JFileChooser chooser = new JFileChooser (path);
        chooser.setDialogType (JFileChooser.SAVE_DIALOG);
        chooser.setDialogTitle ("Projekt speichern unter...");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new MDMFileFilter());
        chooser.addChoosableFileFilter (new MDMFileFilter());
        chooser.setVisible(true);

        int result = chooser.showSaveDialog (new JFrame());
        chooser.setVisible (false);
        if (result == JFileChooser.APPROVE_OPTION)
        {
            path = chooser.getSelectedFile().toString();
            if (!path.endsWith (Conf.getConf().getEntry ("MDMFileEnding")))
            {
                MDMFileFilter chosenFilter = (MDMFileFilter) (chooser.getFileFilter());
                path = path + chosenFilter.getEnding();
            }

            if (!(new File (path).exists()))
            {
                pManager.saveAsProject(new File(path).toPath());
            }
            else
            {
                JOptionPane.showMessageDialog (new JFrame ("Datei überschreiben verboten"), "Die Datei "
                        + new File (path).getName() + " existiert bereits. Speichern unter diesem Namen ist nicht mehr möglich.");
                saveAsProject();
            }
        }
    }




    public void addDomain() 
    {
        String domainName = JOptionPane.showInputDialog("Wie soll die neue Domäne heißen?");
        pManager.addDomain(domainName);
        updateWindow();
    }

    public void swapElem() {}

    public void removeElem() {}


    public void openProject() 
    {
        String path = System.getProperty ("user.home");
        JFileChooser chooser = new JFileChooser (path);
        chooser.setDialogType (JFileChooser.OPEN_DIALOG);
        chooser.setDialogTitle ("Projekt öffnen...");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new MDMFileFilter());
        chooser.addChoosableFileFilter (new MDMFileFilter());
        chooser.setVisible(true);

        int result = chooser.showOpenDialog (new JFrame());
        chooser.setVisible (false);
        if (result == JFileChooser.APPROVE_OPTION)
        {
            path = chooser.getSelectedFile().toString();
            if (!path.endsWith (Conf.getConf().getEntry ("MDMFileEnding")))
            {
                MDMFileFilter chosenFilter = (MDMFileFilter) (chooser.getFileFilter());
                path = path + chosenFilter.getEnding();
            }

            int n;
            if ((new File (path).exists()))
            {
                pManager.openProject(new File(path).toPath());
            }
            else
            {
                JOptionPane.showMessageDialog (new JFrame ("Datei existiert nicht."), "Die Datei " 
                    + new File (path).getName() + " existiert nicht oder ist ungültig. Bitte korrekte Projektdatei öffnen");
                openProject();
            }
        }
    }

    protected void updateWindow ()
    {
        rEngine.initMatrixPanel();
        revalidate();
        repaint();
    }

    public void savedMessage (boolean newVersion)
    {
        if (!newVersion)
        {
            JOptionPane.showMessageDialog (new JFrame ("Projekt gespeichert"), "Das Projekt" 
                + pManager.getPath().toString() + " wurde gespeichert");
            }
        else
        {
            JOptionPane.showMessageDialog (new JFrame ("Projekt gespeichert"), "Das Projekt" 
                + pManager.getPath().toString() + " wurde als neue Version gespeichert");
        }

    }

}
