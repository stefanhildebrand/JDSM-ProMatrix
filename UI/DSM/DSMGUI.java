package UI.DSM;

import UI.Common.*;
import UI.Misc.*;
import UI.MDM.*;

import Datastructure.*;
import Util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.event.*;

import java.util.*;

/**
 * Diese Klasse verarbeitet eine gegebene Matrix zu einem menschenlesbaren Java-Grafik-Objekt,
 * das bequem innerhalb eines Fensters angezeigt werden kann.
 * 
 * @author Stefan Hildebrand 
 * @version v0.01
 */
public class DSMGUI extends JFrame implements GUIInterface
{
    private DSM dsm;

    RenderEngine rEngine;

    private String Title;

    JMenuBar Menue;
    JMenu Datei;
    JMenu Bearbeiten;
    JMenu Extras;
    JMenu Hilfe;

    JMenuItem NewMatrix;

    JMenuItem AddElem;
    JMenuItem SwapElem;
    JMenuItem RemoveElem;
    JMenuItem GetCosts;
    JMenuItem QuickRelEdit;
    JMenuItem ClusterMatrix;
    JMenuItem CycleTest;
    JMenuItem CyclefreeTest;
    JMenuItem SequenceMatrix;
    JMenuItem WhitneyIndex;
    JMenuItem Deviation;
    JMenuItem InitRandom;


    JMenuItem Dokumentation;
    JMenuItem Info;

    private Dimension area;
    ButtonBar guiButtonBar;
    JScrollPane buttonScroller;

    JPanel WorkingPane;
    EntryPanel entryPanel;
    ElementPanelInterface elementPanel;
    MatrixPanel matrixPanel;


    private ProjectManager pManager;

    public DSMGUI(ProjectManager pManager, String title, DSM dsm)
    {
        this (title, dsm);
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
            pManager.endEditMatrix (dsm);
            setVisible(false);
    }

    public DSMGUI(String title, DSM dsm, boolean clustered)
    {
        this (title + " == Clustered", dsm);
        this.dsm = dsm;

        rEngine = new RenderEngine (dsm, this, clustered);
    }

    public DSMGUI(ProjectManager pManager, String title, DSM dsm, boolean clustered)
    {
        this (title, dsm, clustered);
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

    public DSMGUI()
    {
        this ("", new DSM());
    }

    public DSMGUI(String title, DSM dsm)
    {
        super(title);
        this.setIconImage(new ImageIcon(Util.iconPath() + Conf.getConf().getEntry ("Icon")).getImage());

        this.dsm = dsm;
        Title = title;
        if (Title == null || Title.length() < 1)
        {
            Title = Conf.getConf().getEntry("version");
        }
        if (dsm.getMiscData() != null)
        {
            if (dsm.getMiscData().getName() != null && dsm.getMiscData().getName().length() > 0)
            {
                Title = dsm.getMiscData().getName();
            }
            Title += "  " + dsm.getMiscData().getAlgoType().toString();
        }
        this.setTitle(Title);
        rEngine = new RenderEngine (dsm, this);

        this.setLayout(new BoxLayout (getContentPane(), BoxLayout.PAGE_AXIS));

        setMenuBar();

        guiButtonBar = new ButtonBar(this);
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
        addWindowListener (new WindowListener()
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

        NewMatrix = new JMenuItem ("Neu...");
        NewMatrix.setAccelerator (KeyStroke.getKeyStroke ('N', InputEvent.CTRL_DOWN_MASK));
        NewMatrix.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    newMatrix();
                }
            });



        AddElem = new JMenuItem ("Element hinzufügen");
        AddElem.setAccelerator (KeyStroke.getKeyStroke ('A', InputEvent.CTRL_DOWN_MASK));
        AddElem.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    addElem();
                }
            });

        SwapElem = new JMenuItem ("Elemente vertauschen");
        SwapElem.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    swapElem();
                }
            });

        RemoveElem = new JMenuItem ("Element löschen");
        RemoveElem.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    removeElem();
                }
            });


        QuickRelEdit = new JMenuItem ("Quick Relation Editor");
        QuickRelEdit.setAccelerator (KeyStroke.getKeyStroke ('E', InputEvent.CTRL_DOWN_MASK));
        QuickRelEdit.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    quickRelationEdit();
                }
            });

        //@Debug
        GetCosts = new JMenuItem ("Matrix bewerten");
        GetCosts.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    getCosts();
                }
            });

        WhitneyIndex = new JMenuItem ("WhitneyIndex berechnen");
        WhitneyIndex.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    whitneyIndex();
                }
            });

        Deviation = new JMenuItem ("Deviation berechnen");
        Deviation.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    deviate();
                }
            });

        ClusterMatrix = new JMenuItem ("Matrix clustern");
        ClusterMatrix.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    cluster();
                }
            });

        InitRandom = new JMenuItem ("Zufallsmatrix erzeugen");
        InitRandom.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                initRandom();
            }
        });

        //@Debug
        CycleTest = new JMenuItem ("Zykelfinder testen");
        CycleTest.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    dsm.testCycles();
                }
            });

        //@Debug
        CyclefreeTest = new JMenuItem ("Zykelentferner testen");
        CyclefreeTest.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    new DSMGUI("Zykelfrei", dsm.testCyclefree());
                }
            });

        SequenceMatrix = new JMenuItem ("Matrix sequencen");
        SequenceMatrix.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    sequence();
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

        Bearbeiten.add (AddElem);
        Bearbeiten.add (SwapElem);
        Bearbeiten.add (RemoveElem);
        Bearbeiten.addSeparator();
        Bearbeiten.add (QuickRelEdit);
        Bearbeiten.addSeparator();
        Bearbeiten.add (ClusterMatrix);
        Bearbeiten.add (SequenceMatrix);
        Bearbeiten.addSeparator();

        Extras.add (GetCosts);
        Extras.add (CycleTest);
        Extras.add (CyclefreeTest);
        Extras.add (WhitneyIndex);
        Extras.add (Deviation);
        Extras.add (InitRandom);

        Hilfe.add (Dokumentation);
        Hilfe.add (Info);

        this.setJMenuBar (Menue);
    }

    public void newMatrix ()
    {
        new DSMGUI(Conf.getConf().getEntry("version") + " == neue DSM", new DSM());
    }

    public void cluster ()
    {
        double[] params = clusterParamDialog();
        if (params == null) return;
        int steps = (int) params[0];
        double powec = params[1];
        double powdep = params[2];
        double powbid = params[3];

        if (Conf.getConf().isTesting())
        {
            System.out.println ("Starte Clustering-Vorgang mit folgenden Parametern:");
            System.out.println ("steps = " + steps + "\t powec = " + powec + "\t powdep = " + powdep + "\t powbid = " + powbid);
        }

        long startTime = System.currentTimeMillis();

        DSM clusterDSM = dsm.clusterOptimal (powec, powdep, powbid);

        long endTime = System.currentTimeMillis();
        
        if (Conf.getConf().getBooleanEntry("MeasureTime"))
        {
            System.err.println ("Clustering completed for " + dsm.getDimension() + " elements.");
            System.err.println ("Time needed:\t " + (endTime-startTime)/1000.0 + " s");
        }
        
        if (pManager == null)
        {
            new DSMGUI("Geclusterte Matrix", clusterDSM, true);
        }
        else
        {
            new DSMGUI(pManager, "Geclusterte Matrix", clusterDSM, true);
            this.setVisible(false);
        }
    }

    public void sequence()
    {
       
            long startTime = System.currentTimeMillis();
            DSM seqDSM = dsm.testSequencing();
            long endTime = System.currentTimeMillis();
        
            if (Conf.getConf().getBooleanEntry("MeasureTime"))
            {
                System.err.println ("Sequencing completed for " + dsm.getDimension() + " elements.");
                System.err.println ("Time needed:\t " + (endTime-startTime)/1000.0 + " s");
            }
        
        if (pManager == null)
        {
            new DSMGUI("Sequenced", seqDSM);
        }
        else
        {
            new DSMGUI(pManager, "Sequenced", seqDSM);
            setVisible (false);
        }
    }

    //@Debug
    public void whitneyIndex()
    {
        double WI = dsm.whitneyIndex();
        JOptionPane.showMessageDialog(new JFrame(), "Whitney-Index der Matrix: " + WI);
    }

    //@Debug
    public void deviate ()
    {
        double deviation = dsm.clusterSizeDeviation();
        JOptionPane.showMessageDialog(new JFrame(), "Deviation der Matrix: " + deviation);
    }

    public void initRandom() {
        String s;
        s = (String)JOptionPane.showInputDialog(new JFrame(), "Wie groß soll die Zufallsmatrix sein?");
        int n = (int) Double.parseDouble (s);
        dsm.initRandom (n);
    }



    JSlider stepsSlider, powecSlider, powdepSlider, powbidSlider;
    JLabel stepsLabel, powecLabel, powdepLabel, powbidLabel;

    public double[] clusterParamDialog ()
    {
        ///super (new JFrame("Parameter für Clustering-Algorithmus festlegen"));
        //this.setLayout (new BoxLayout (this.getContentPane(), BoxLayout.PAGE_AXIS));
        Font labelFont = new Font(new JLabel("x").getFont().getFontName(), Font.PLAIN, new JLabel("x").getFont().getSize());
        stepsSlider = new JSlider (0, 1000000, 1000);
        stepsSlider.setMajorTickSpacing( 100000-1 );
        stepsSlider.setPaintTicks( true );
        Hashtable stepsTable = new Hashtable();
        {
            JLabel label = new JLabel ("<html>0</html>");
            label.setFont (labelFont);
            stepsTable.put (new Integer (0), label);
        }
        {
            JLabel label = new JLabel ("<html>100</html>");
            label.setFont (labelFont);
            stepsTable.put (new Integer (100), label);
        }
        for (int i = 0; i <= 10; i+=5)
        {
            JLabel label = new JLabel ("<html>" + i*100000 + "</html>");
            label.setFont (labelFont);
            stepsTable.put (new Integer (100000*i), label);
        }
        stepsSlider.setLabelTable (stepsTable);
        stepsSlider.setPaintLabels(true);

        powecSlider = new JSlider (1, 1000, 20);
        powecSlider.setMajorTickSpacing( 100-1 );
        Hashtable powecTable = new Hashtable();
        {JLabel label = new JLabel ("<html>0</html>");
            label.setFont (labelFont);
            powecTable.put (new Integer (0), label);}
        for (int i = 1; i <= 100; i+=100)
        {
            JLabel label = new JLabel ("<html>" + i*0.1 + "</html>");
            label.setFont (labelFont);
            powecTable.put (new Integer (i), label);
        }
        {JLabel label = new JLabel ("<html>10</html>");
            label.setFont (labelFont);
            powecTable.put (new Integer (110), label);}
        for (int i = 200; i <= 1000; i+=200)
        {
            JLabel label = new JLabel ("<html>" + (int) (i*0.1) + "</html>");
            label.setFont (labelFont);
            powecTable.put (new Integer (i), label);
        }
        powecSlider.setLabelTable (powecTable);
        powecSlider.setPaintTicks( true );
        powecSlider.setPaintLabels(true);

        powdepSlider = new JSlider (1, 1000, 10);
        powdepSlider.setMajorTickSpacing( 100-1 );

        powdepSlider.setLabelTable (powecTable);
        powdepSlider.setPaintTicks( true );
        powdepSlider.setPaintLabels(true);

        powbidSlider = new JSlider (1, 1000, 10);
        powbidSlider.setMajorTickSpacing( 100-1 );

        powbidSlider.setLabelTable (powecTable);
        powbidSlider.setPaintTicks( true );
        powbidSlider.setPaintLabels(true);

        stepsLabel = new JLabel ();
        powecLabel = new JLabel ();
        powdepLabel = new JLabel ();
        powbidLabel = new JLabel ();
        SliderLabels ();

        stepsSlider.addChangeListener( new ChangeListener() 
            {
                @Override public void stateChanged( ChangeEvent e ) 
                {
                    SliderLabels ();
                }
            });
        powecSlider.addChangeListener( new ChangeListener() 
            {
                @Override public void stateChanged( ChangeEvent e ) 
                {
                    SliderLabels ();
                }
            });
        powdepSlider.addChangeListener( new ChangeListener() 
            {
                @Override public void stateChanged( ChangeEvent e ) 
                {
                    SliderLabels ();
                }
            });
        powbidSlider.addChangeListener( new ChangeListener() 
            {
                @Override public void stateChanged( ChangeEvent e ) 
                {
                    SliderLabels ();
                }
            });

        Object[] message = {/*stepsLabel, stepsSlider, new JSeparator (SwingConstants.HORIZONTAL),*/ powecLabel, powecSlider, new JSeparator (SwingConstants.HORIZONTAL), 
                powdepLabel, powdepSlider, new JSeparator (SwingConstants.HORIZONTAL), powbidLabel, powbidSlider};

        JOptionPane pane = new JOptionPane (message,  JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog ClusterParamDialog = pane.createDialog (new JFrame(), "Parameter für Clustering-Algorithmus festlegen");
        ClusterParamDialog.setSize(400, (int) ClusterParamDialog.getSize().getHeight());
        ClusterParamDialog.setVisible(true);

        double[] ret = new double[4];
        ret[0] = 0;//stepsSlider.getValue();
        ret[1] = powecSlider.getValue()/10.0;
        ret[2] = powdepSlider.getValue()/10.0;
        ret[3] = powbidSlider.getValue()/10.0;

        /**
         * TODO: Abbrechen bei Clustering-Algo: clustern nicht ausführen!!!
         */
        if (pane.getValue() == null)
        {
            return null;
        }

        return ret;
    }

    private void SliderLabels ()
    {
        Font labelFont = new Font(stepsLabel.getFont().getFontName(), Font.PLAIN, stepsLabel.getFont().getSize());
        stepsLabel.setText ("<html>Wie viele <b>Schritte</b> sollen gegangen werden?<br><b>" + stepsSlider.getValue() + "</b></html>");
        stepsLabel.setFont(labelFont); 
        powecLabel.setText ("<html>Wie groß soll der Parameter <b>powcc</b> sein?<br><b>" + powecSlider.getValue()/10.0 + "</b></html>");
        powecLabel.setFont(labelFont); 
        powdepLabel.setText ("<html>Wie groß soll der Parameter <b>powdep</b> sein?<br><b>" + powdepSlider.getValue()/10.0 + "</b></html>");
        powdepLabel.setFont(labelFont); 
        powbidLabel.setText ("<html>Wie groß soll der Parameter <b>powbid</b> sein?<br><b>" + powbidSlider.getValue()/10.0 + "</b></html>");
        powbidLabel.setFont(labelFont); 
    }

    public void addElem ()
    {
        int i = rEngine.getSelectedColumn();
        if (dsm.getElements().length != 0)
        {
            ++i;
        }

        String name = (String) JOptionPane.showInputDialog(new JFrame(),
                "Wie soll das neue Element heißen?",
                "Name für neues Element");

        if (name != null)
        {
            dsm.insertElement(i, new MatrixElement(name));
            update(i);
        }

    }

    public void removeElem()
    {
        int i = rEngine.getSelectedColumn();
        if (i == -1) {
            i = rEngine.getSelectedRow();
        }

        /*String ind = (String) JOptionPane.showInputDialog(new JFrame(),
        "Welches Element soll gelöscht werden? Geben Sie den Index an!",
        "Index für zu löschendes Element");
        int index = Integer.parseInt (ind);*/

        Object[] options = {"Ja, l\u00f6schen", "Nein, abbrechen", "Abbrechen"};

        int n = JOptionPane.showOptionDialog(new JFrame(), "Soll das Element \"" + dsm.getElementInLine(i).getName() + "\" wirklich unwiderruflich gel\u00f6scht werden?", "Element " + dsm.getElementInLine(i).getName() + " wirklich l\u00f6schen?",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[2]);

        if (n == JOptionPane.YES_OPTION)
        {
            dsm.removeElement(i);
            update();
        }
    }

    public void swapElem()
    {
        String index1 = (String) JOptionPane.showInputDialog(new JFrame(),
                "Welche Elemente sollen vertauscht werden? Geben Sie den Index des ersten an!",
                "Index für zu tauschendes Element 1");
        int i1 = Integer.parseInt (index1);

        String index2 = (String) JOptionPane.showInputDialog(new JFrame(),
                "Welche Elemente sollen vertauscht werden? Geben Sie den Index des zweiten an!",
                "Index für zu tauschendes Element 2");
        int i2 = Integer.parseInt (index2);
        dsm.swapElement(i1, i2);

        update();
    }

    private DSMGUI update ()
    {
        DSMGUI newgui = null;
        if (pManager == null)
        {
            newgui = new DSMGUI(Title, this.dsm);
        }
        else
        {  
            newgui = new DSMGUI(pManager, Title, this.dsm);
        }
        newgui.setBounds(getBounds());
        newgui.setSelectedCell(rEngine.getSelectedRow(), rEngine.getSelectedColumn());
        setVisible(false);
        return newgui;
    }

    /**
     * nur bei addElem zu verwenden!!!
     */
    private void update (int newElemInd)
    {
        DSMGUI newgui = update();
        newgui.setSelectedCell(newElemInd, newElemInd);
    }

    public void setSelectedCell (int row, int col)
    {
        rEngine.setSelectedCell(row, col);
    }

    //@Debug
    public void getCosts()
    {
        String s = (String)JOptionPane.showInputDialog(new JFrame(), "Wie groß soll der Parameter powec sein?");
        double powec = Double.parseDouble (s);                

        double costs = dsm.getCosts (powec);
        JOptionPane.showMessageDialog(new JFrame(), "Gesamtkosten der Matrix: " + costs);
    }

    public void quickRelationEdit()
    {
        int elemIndex = rEngine.getSelectedRow();
        if (elemIndex < 0)
        {
            quickRelationEdit (rEngine.getSelectedColumn());
        }
        else
        {
            quickRelationEdit (elemIndex);
        }
    }

    public void quickRelationEdit (int elemIndex)
    {
        new QuickRelationEditor(this, dsm, elemIndex);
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
        rEngine.updateTable();
    }

    public void setEntryPanel (int row, int col)
    {
        if (col < 0 && row < 0)
        {
            setMatrixPanel();
        }
        else if (col < 0) 
        {
            setElementPanel (row, row);
        }
        else if (row < 0)
        {
            setElementPanel (col, col);
        }
        else
        {
            removePanel();
            if (row == col)
            {
                updateWindow ();
                return;
            }
            entryPanel = new EntryPanel (this, dsm, row, col, true);
            WorkingPane.add (entryPanel, BorderLayout.LINE_END);

            rEngine.updateTable();
            updateWindow ();
        }
    }

    public void setElementPanel (int row, int col)
    {
        if (row < 0 && col < 0)
        {
            setMatrixPanel();
        }
        else
        {
            removePanel();
            elementPanel = new DSMElementPanel (this, dsm, row, row, dsm.getElementInLine(row));
            WorkingPane.add (elementPanel, BorderLayout.LINE_END);
            rEngine.updateTable();
            updateWindow();
        }
    }

    public void setMatrixPanel()
    {
        removePanel();
        matrixPanel = new MatrixPanel (this, dsm, dsm.getMiscData());
        WorkingPane.add (matrixPanel, BorderLayout.LINE_END);
        if (dsm.getMiscData() != null)
        {
            if (dsm.getMiscData().getName() != null && dsm.getMiscData().getName().length() > 0)
            {
                setTitle (dsm.getMiscData().getName() + "  " + dsm.getMiscData().getAlgoType().toString());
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
        else if (col < 0)
        {
            setElementPanel (row, row);
            quickRelationEdit (row);
        }
        else if (row < 0)
        {
            setElementPanel (col, col);
            quickRelationEdit (col);
        }
        else if (row != col)
        {
            setEntryPanel (row, col);
            entryPanel.edit();
        }
    }


    public void mouseClicked(MouseEvent e){}

    public void mouseEntered(MouseEvent e){}

    public void mouseExited(MouseEvent e){}

    public void mousePressed(MouseEvent e){}
}
