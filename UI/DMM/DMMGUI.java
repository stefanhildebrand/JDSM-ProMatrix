package UI.DMM;

import UI.Common.*;
import UI.Misc.*;

import Datastructure.*;
import Util.*;

import UI.MDM.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Beschreiben Sie hier die Klasse DMMGUI.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class DMMGUI extends JFrame implements GUIInterface
{
    private DMM dmm;
    DMMRenderEngine rEngine;
    private String title;

    JMenuBar Menue;
    JMenu Datei;
    JMenu Bearbeiten;
    JMenu Extras;
    JMenu Hilfe;

    JMenuItem QuickRelEdit;
    JMenuItem PrintMatrix;

    JMenuItem Dokumentation;
    JMenuItem Info;

    private Dimension area;
    DMMButtonBar guiButtonBar;
    JScrollPane buttonScroller;

    JPanel WorkingPane;
    EntryPanel entryPanel;
    ElementPanelInterface elementPanel;
    MatrixPanel matrixPanel;

    
    private ProjectManager pManager;


    public DMMGUI (ProjectManager pManager, String title, DMM dmm)
    {
        this (title, dmm);
        this.pManager = pManager;
        setDefaultCloseOperation (JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener (new WindowListener ()
            {
                public void windowOpened (WindowEvent e)
                {}
                public void windowClosing (WindowEvent e)
                {//Hier Abfrage, ob schon gespeichert
                    endEditMatrix();
                }

                public void windowClosed (WindowEvent e)
                {
                    endEditMatrix();
                }

                public void windowIconified (WindowEvent e)
                {}

                public void windowDeiconified (WindowEvent e)
                {}

                public void windowActivated (WindowEvent e)
                {}

                public void windowDeactivated (WindowEvent e)
                {}
            });

    }
    
    private void endEditMatrix ()
    {
            pManager.endEditMatrix (dmm);
            setVisible(false);
    }
    
    public DMMGUI (String title, DMM dmm)
    {
        super(title);
        this.setIconImage(new ImageIcon(Util.iconPath() + Conf.getConf().getEntry ("Icon")).getImage());
        
        this.dmm = dmm;
        this.title = title;
        if (this.title == null || title.length() < 1)
        {
            this.title = Conf.getConf().getEntry("version");
        }
        if (dmm.getMiscData() != null)
        {
            if (dmm.getMiscData().getName() != null && dmm.getMiscData().getName().length() > 0)
            {
                this.title = dmm.getMiscData().getName();
            }
            this.title += "  " + dmm.getMiscData().getAlgoType().toString();
        } 
        this.setTitle(this.title);
        rEngine = new DMMRenderEngine (dmm, this);

        this.setLayout(new BoxLayout (getContentPane(), BoxLayout.PAGE_AXIS));

        setMenuBar();

        guiButtonBar = new DMMButtonBar(this);
        buttonScroller = new JScrollPane(guiButtonBar);

        guiButtonBar.setPreferredSize(new Dimension(Conf.getConf().getIntEntry("IconPanelWidth")*guiButtonBar.getNumberOfIcons(),Conf.getConf().getIntEntry("IconPanelHeight")+10));
        guiButtonBar.setMinimumSize(new Dimension(Conf.getConf().getIntEntry("IconPanelWidth")*guiButtonBar.getNumberOfIcons(),Conf.getConf().getIntEntry("IconPanelHeight")));
        buttonScroller.setMinimumSize(new Dimension(300,Conf.getConf().getIntEntry("IconPanelHeight")));
        buttonScroller.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        add (buttonScroller, BorderLayout.PAGE_START);

        WorkingPane = new JPanel();
        WorkingPane.setLayout (new BorderLayout());//(new BoxLayout (WorkingPane, BoxLayout.LINE_AXIS));
        WorkingPane.add (rEngine, BorderLayout.CENTER);
        add (WorkingPane);

        add(Box.createVerticalGlue());

        pack();
        setExtendedState(Frame.MAXIMIZED_BOTH);
        
        setMatrixPanel();

        Component thisWindow = this;
        setDefaultCloseOperation (JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener (new WindowListener ()
        {
            public void windowOpened (WindowEvent e)
            {}
            public void windowClosing (WindowEvent e)
            { endEditMatrix(); }
            public void windowClosed (WindowEvent e)
            {
                
            }
            public void windowIconified (WindowEvent e)
            {}
            public void windowDeiconified (WindowEvent e)
            {}
            public void windowActivated (WindowEvent e)
            {}
            public void windowDeactivated (WindowEvent e)
            {}
        });
        this.setVisible(true);
     }

    private void setMenuBar()
    {
        Menue = new JMenuBar ();
        Datei = new JMenu ("Datei");
        Bearbeiten = new JMenu ("Bearbeiten");
        Extras = new JMenu ("Extras");
        Hilfe = new JMenu ("Hilfe");



        QuickRelEdit = new JMenuItem ("Quick Line Editor");
        QuickRelEdit.setAccelerator (KeyStroke.getKeyStroke ('E', InputEvent.CTRL_DOWN_MASK));
        QuickRelEdit.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    quickLineEdit();
                }
            });

        PrintMatrix = new JMenuItem ("Matrix ausdrucken");
        PrintMatrix.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    rEngine.printDMM();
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


        Bearbeiten.add (QuickRelEdit);
        Bearbeiten.addSeparator();


        Hilfe.add (Dokumentation);
        Hilfe.add (Info);

        this.setJMenuBar (Menue);
    }


    private DMMGUI update ()
    {
        DMMGUI newgui;
        if (pManager == null)
        {
            newgui = new DMMGUI (title, this.dmm);
        }
        else
        {
            newgui = new DMMGUI (pManager, title, this.dmm);
        }
        newgui.setBounds(getBounds());
        newgui.setSelectedCell(rEngine.getSelectedRow(), rEngine.getSelectedColumn());
        setVisible(false);
        return newgui;
    }

    public void setSelectedCell (int row, int col)
    {
        rEngine.setSelectedCell(row, col);
    }

    public void quickLineEdit()
    {
        int elemIndex = rEngine.getSelectedRow();
        if (elemIndex < 0)
        {
            quickColumnEdit();
        }
        else
        {
            quickRelationEdit (elemIndex, true);
        }
    }
    public void quickColumnEdit ()
    {
        int elemIndex = rEngine.getSelectedColumn();
        quickRelationEdit (elemIndex, false);
    }

    public void quickRelationEdit (int elemIndex, boolean elemInLine)
    {
        MatrixElement elem;
        MatrixElement[] relElems;
        if (elemInLine)
        {
            elem = dmm.getElementInLine(elemIndex);
            relElems = dmm.getElementsInCols();
        }
        else
        {
            elem = dmm.getElementInColumn(elemIndex);
            relElems = dmm.getElementsInLines();
        }
        new DMMQuickRelationEditor(this, dmm, elemIndex, elem, relElems, elemInLine);
    }


    public void removePanel ()
    {
        if (matrixPanel != null)
        {
            WorkingPane.remove(matrixPanel);
            matrixPanel = null;
        }
        if (entryPanel != null)
        {
            WorkingPane.remove (entryPanel);
            entryPanel = null;
        }
        if (elementPanel != null)
        {
            WorkingPane.remove (elementPanel);
            elementPanel = null;
        }   
    }

    protected void updateWindow ()
    {
        revalidate();
        repaint();
    }

    public void setEntryPanel (int row, int col)
    {
        if (col < 0 && row < 0)
        {
                setMatrixPanel();
        }
        else if (col < 0 || row < 0) 
        {
            setElementPanel (row, col);
        }      
        else
        {
            removePanel();
            entryPanel = new EntryPanel (this, dmm, row, col, false);
            WorkingPane.add (entryPanel, BorderLayout.LINE_END);
        }
        rEngine.updateTable();
        updateWindow ();
    }

    public void setElementPanel (int row, int col)
    {
        removePanel();
        if (row < 0 && col < 0)
        {
            setMatrixPanel();
        }
        else if (row < 0)
        {
            elementPanel = new DMMElementPanel (this, dmm, row, col, dmm.getElementInColumn(col));
        }
        else
        {
            elementPanel = new DMMElementPanel (this, dmm, row, col, dmm.getElementInLine(row));
        }
        
        WorkingPane.add (elementPanel, BorderLayout.LINE_END);
        rEngine.updateTable();
        updateWindow();
    }
    public void setMatrixPanel()
    {
        removePanel();
        matrixPanel = new MatrixPanel (this, dmm, dmm.getMiscData());
        WorkingPane.add (matrixPanel, BorderLayout.LINE_END);
        if (dmm.getMiscData() != null)
        {
            if (dmm.getMiscData().getName() != null && dmm.getMiscData().getName().length() > 0)
            {
                setTitle (dmm.getMiscData().getName() + "  " + dmm.getMiscData().getAlgoType().toString());
            }
        }
        updateWindow();
    }

    public void editEntry (int row, int col)
    {
        if (col < 0 && row < 0)
        {
            setMatrixPanel();
        }
        else if (row < 0 || col < 0)
        {
            setElementPanel (row, col);
            
             if (row < 0)
             {
                 quickColumnEdit ();
              }
              else
              {
                  quickLineEdit ();
             }
        }
        else
        {
            setEntryPanel (row, col);
            entryPanel.edit();
        }
    }

    public void mouseReleased(MouseEvent e) 
    {
        guiButtonBar.setPreferredSize(area);
        guiButtonBar.revalidate();
        guiButtonBar.repaint();
    }

    public void mouseClicked(MouseEvent e){}

    public void mouseEntered(MouseEvent e){}

    public void mouseExited(MouseEvent e){}

    public void mousePressed(MouseEvent e){}
}
