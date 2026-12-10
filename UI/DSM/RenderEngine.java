package UI.DSM;

import Datastructure.DSMAlgo.DSMCluster;
import Datastructure.DSMAlgo.MatrixCycle;
import UI.Common.*;

import Datastructure.*;
import Util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.table.*;
import javax.swing.event.*;
import javax.swing.border.*;
import javax.swing.text.*;

import java.util.*;

/**
 * Diese Klasse verarbeitet eine gegebene Matrix zu einem menschenlesbaren Java-Grafik-Objekt,
 * das bequem innerhalb eines Fensters angezeigt werden kann.
 * 
 * @author Stefan Hildebrand 
 * @version v0.01
 */
public class RenderEngine extends JPanel
{
    private DSM dsm;
    private DSMGUI DSMGUI;

    private MatrixElement[] elements;
    private MatrixEntry[][] entries;

    private JPanel rightArrow;
    private JPanel downArrow;

    private JSlider zoomSlider;
    private int defFontSize = 12;
    private double zoomFactor = 1.0;
    private int curFontSize = (int) (defFontSize * zoomFactor + 0.5);
    private int originalRowHeight;

    private JTable table;
    private int lines = 2;

    private JTable rowHeaderTable;

    private JButton upperLeftCorner; 

    private long lastClick = 0;
    private int lastX = 0;
    private int lastY = 0;

    private int selectedRow;
    private int selectedCol;

    private JScrollPane scrollPane;

    public RenderEngine (DSM dsm, DSMGUI DSMGUI, boolean clustered)
    {
        this (dsm, DSMGUI);
        //this.Core = Core;

        table.setDefaultRenderer(MatrixElement.class, new FirstColBold());//new ClusterFirstCol());
        table.setDefaultRenderer (MatrixEntry.class, new DSMEntryRenderer());
        table.getTableHeader().setDefaultRenderer(new HeadBold());//ClusterHead());

        ToolTipManager.sharedInstance().setDismissDelay(0);
        ToolTipManager.sharedInstance().setReshowDelay(0);
        //ToolTipManager.sharedInstance().setDismissDelay(5);        
        ToolTipManager.sharedInstance().setLightWeightPopupEnabled(true);
    }

    public RenderEngine (DSM dsm, DSMGUI guii)
    {
        super();
        this.dsm = dsm;
        this.DSMGUI = guii;
        this.setLayout (null);

        //names = new String[Core.getElements().length];
        elements = new MatrixElement[dsm.getElements().length];
        for (int i = 0; i < elements.length; ++i)
        {
            elements[i] = dsm.getElements()[i];
        }
        entries = dsm.getTableToDisplay();

        initTable();
        initRowHeaderTable();

        upperLeftCorner = new JButton ("===");
        upperLeftCorner.setVerticalAlignment(JLabel.CENTER);
        upperLeftCorner.setHorizontalAlignment(JLabel.CENTER);
        upperLeftCorner.setBorder (BorderFactory.createRaisedSoftBevelBorder());
        //upperLeftCorner.setOpaque (false);
        upperLeftCorner.addMouseListener(new MouseAdapter()
            {
                @Override
                public void mouseClicked (MouseEvent evt)
                {
                    long timeNow = System.currentTimeMillis();
                    int row = -1;
                    int col = -1;
                    selectedRow = row;
                    selectedCol = col;
                    cellClicked (timeNow, evt, row, col);
                }            
            });
        upperLeftCorner.addMouseWheelListener(new mouseWheelZoomer ());

        scrollPane = new JScrollPane(table, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollPane.setRowHeaderView(rowHeaderTable);
        scrollPane.setCorner (JScrollPane.UPPER_LEFT_CORNER, upperLeftCorner);
        scrollPane.addMouseWheelListener(new mouseWheelZoomer ());
        //scrollPane.setPreferredSize (new Dimension (400, 800));

        //scrollPane.setViewportView(table);

        rightArrow = new JPanel();
        rightArrow.setLayout (new BoxLayout(rightArrow, BoxLayout.LINE_AXIS));
        JLabel rightLabel = new JLabel ("... hängt ab von ...");
        rightLabel.setIcon(new ImageIcon(new ImageIcon (Util.iconPath() + Conf.getConf().getEntry("RightArrow")).getImage().
                getScaledInstance(Conf.getConf().getIntEntry("ArrowWidth"), Conf.getConf().getIntEntry("ArrowHeight"), Image.SCALE_SMOOTH)));
        rightLabel.setIconTextGap(-1*((int) (Conf.getConf().getIntEntry("ArrowWidth")/2.0)+100));
        rightLabel.setForeground (Color.WHITE);
        rightArrow.add (Box.createHorizontalGlue());
        rightArrow.add (rightLabel);

        setZoomSlider();

        downArrow = new JPanel();
        downArrow.add (new JIconButton (Util.iconPath() +Conf.getConf().getEntry ("DownArrow")));
        downArrow.add (new JLabel ("... beeinflusst ...")); 
        downArrow = new JPanel();
        String downString = "... beeinflusst ...";
        downString = Rendering.verticalText (downString);
        JLabel downLabel = new JLabel (downString);
        downLabel.setIcon(new ImageIcon(new ImageIcon (Util.iconPath() + Conf.getConf().getEntry("DownArrow")).getImage().
                getScaledInstance(Conf.getConf().getIntEntry("ArrowHeight"), (int)(Conf.getConf().getIntEntry("ArrowWidth")*2.0/3.0), Image.SCALE_SMOOTH)));
        downLabel.setIconTextGap(-1*((int) (Conf.getConf().getIntEntry("ArrowHeight")/2.0)+4));
        downLabel.setForeground (Color.WHITE);
        downArrow.add (downLabel);

        this.setLayout (new BorderLayout());
        this.add (scrollPane, BorderLayout.CENTER);
        this.add (rightArrow, BorderLayout.PAGE_START);
        this.add (downArrow, BorderLayout.LINE_START);

        //this.addMouseWheelListener(new mouseWheelZoomer ());

        this.setPreferredSize (new Dimension (800, 800));
        /**
         * Hier steht, ob die Tabelle immer gescrollt oder immer geschrumpft wird!!!!
         */
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        this.setVisible(true);
    }



    public boolean[] clusterBorders (int row, int col)
    {
        boolean[] cBorders = {false, false, false, false};//new int[4];

        DSMCluster rowCluster = dsm.getElements()[row].getCluster();
        DSMCluster colCluster = dsm.getElements()[col].getCluster();
        if (rowCluster == null || colCluster == null) return cBorders;
        if (!rowCluster.getID().equals (colCluster.getID())) return cBorders;
        //Sind die beiden Cluster nicht identisch, ist die Beziehung clusterübergreifend und
        // braucht nicht markiert zu werden.

        //Index 0: untere Kante ist Clusterkante
        try
        {
            DSMCluster lowerCluster = dsm.getElements()[row+1].getCluster();
            if (!lowerCluster.getID().equals (rowCluster.getID()))
            {
                cBorders[0] = true;
            }
        } catch (Exception ex) {}
        //Index 1: rechte Kante ist Clusterkante
        try
        {
            DSMCluster rightCluster = dsm.getElements()[col+1].getCluster();
            if(!rightCluster.getID().equals (colCluster.getID()))
            {
                cBorders[1] = true;
            }
        } catch (Exception ex) {}
        //Index 2: obere Kante ist Clusterkante
        try
        {
            DSMCluster upperCluster = dsm.getElements()[row-1].getCluster();
            if (!upperCluster.getID().equals (rowCluster.getID()))
            {
                cBorders[2] = true;
            }
        } catch (Exception ex) {}
        //Index 3: linke Kante ist Clusterkante
        try
        {
            DSMCluster leftCluster = dsm.getElements()[col-1].getCluster();
            if(!leftCluster.getID().equals (colCluster.getID()))
            {
                cBorders[3] = true;
            }
        } catch (Exception ex) {}

        return cBorders;
    }

    public boolean clusterBorder (int element)
    {
        if (dsm.getDimension() > element+1)
        {
            if (dsm.getElements()[element].getCluster() != null && dsm.getElements()[element+1].getCluster()!=null)
            {
                if (!dsm.getElements()[element].getCluster().getID().equals(dsm.getElements()[element+1].getCluster().getID()))
                {
                    return true;
                }
                else
                {
                    return false;
                }
            }
            else
            {
                return false;
            }
        }
        else
        {
            return false;
        }
    }

    public boolean[] cycleBorders (int row, int col)
    {
        boolean[] cBorders = {false, false, false, false};//new int[4];

        MatrixCycle rowCycle = dsm.getElements()[row].getCycle();
        MatrixCycle colCycle = dsm.getElements()[col].getCycle();
        if (rowCycle == null || colCycle == null) return cBorders;
        if (!rowCycle.equals (colCycle)) return cBorders;
        //Sind die beiden Cluster nicht identisch, ist die Beziehung clusterübergreifend und
        // braucht nicht markiert zu werden.

        //Index 0: untere Kante ist Clusterkante
        try
        {
            MatrixCycle lowerCycle = dsm.getElements()[row+1].getCycle();
            if (!rowCycle.equals (lowerCycle))
            {
                cBorders[0] = true;
            }
        } catch (Exception ex) {}
        //Index 1: rechte Kante ist Clusterkante
        try
        {
            MatrixCycle rightCycle = dsm.getElements()[col+1].getCycle();
            if(!colCycle.equals (rightCycle))
            {
                cBorders[1] = true;
            }
        } catch (Exception ex) {}
        //Index 2: obere Kante ist Clusterkante
        try
        {
            MatrixCycle upperCycle = dsm.getElements()[row-1].getCycle();
            if (!rowCycle.equals (upperCycle))
            {
                cBorders[2] = true;
            }
        } catch (Exception ex) {}
        //Index 3: linke Kante ist Clusterkante
        try
        {
            MatrixCycle leftCycle = dsm.getElements()[col-1].getCycle();
            if(!colCycle.equals (leftCycle))
            {
                cBorders[3] = true;
            }
        } catch (Exception ex) {}

        return cBorders;
    }


    public boolean cycleBorder (int element)
    {
        if (dsm.getDimension() > element+1)
        {
            if (dsm.getElements()[element].getCycle() != null && !dsm.getElements()[element].getCycle().equals(dsm.getElements()[element+1].getCycle()))
            {
                return true;
            }
            if (dsm.getElements()[element+1].getCycle() != null && !dsm.getElements()[element+1].getCycle().equals(dsm.getElements()[element].getCycle()))
            {
                return true;
            }
            return false;
        }
        else
        {
            return false;
        }
    }







    private void setZoomSlider ()
    {
        zoomSlider = new JSlider (0, 50, 10);

        zoomSlider.setMajorTickSpacing(10);
        zoomSlider.setMinorTickSpacing(2);
        zoomSlider.setPaintTicks(true);

        Font labelFont = new Font(new JLabel("x").getFont().getFontName(), Font.PLAIN, new JLabel("x").getFont().getSize());

        Hashtable zoomTable = new Hashtable();
        {
            JLabel label = new JLabel ("<html>-</html>");
            label.setFont (labelFont);
            zoomTable.put (new Integer (1), label);
        }
        {
            JLabel label = new JLabel ("<html>+</html>");
            label.setFont (labelFont);
            zoomTable.put (new Integer (50), label);
        }
        for (int i = 10; i < 50; i+=10)
        {
            JLabel label = new JLabel ("<html>" + (i/10.0) + "</html>");
            label.setFont (labelFont);
            zoomTable.put (new Integer (i), label);
        }
        zoomSlider.setLabelTable (zoomTable);
        zoomSlider.setPaintLabels(true);

        zoomSlider.addChangeListener(new ChangeListener ()
            {
                public void stateChanged (ChangeEvent e)
                {
                    refreshAfterZoom();
                }
            });
        zoomSlider.addMouseWheelListener(new MouseWheelListener ()
            {
                public void mouseWheelMoved(MouseWheelEvent e)
                {
                    //if (e.isControlDown())
                    {
                        zoomSlider.setValue(zoomSlider.getValue() + e.getWheelRotation());
                    }
                }
            });

        JLabel zoomLabel = new JLabel ("Zoom: ");

        JPanel zoomPanel = new JPanel();
        zoomPanel.setLayout (new BoxLayout (zoomPanel, BoxLayout.LINE_AXIS));

        zoomPanel.add (zoomLabel);//, BorderLayout.LINE_START);
        zoomPanel.add (zoomSlider);//, BorderLayout.LINE_END);

        zoomPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        rightArrow.add (Box.createHorizontalGlue());
        rightArrow.add (zoomPanel);//, BorderLayout.LINE_END);
    }

    class mouseWheelZoomer implements MouseWheelListener
    {
        public void mouseWheelMoved(MouseWheelEvent e)
        {
            if (e.isControlDown())
            {
                zoomSlider.setValue(zoomSlider.getValue() - e.getWheelRotation());
            }
        }
    }

    private void refreshAfterZoom()
    {
        zoomFactor =     zoomSlider.getValue()/10.0;
        curFontSize = (int) Math.round(defFontSize * zoomFactor);
        table.setPreferredSize(new Dimension ((int) Math.round(zoomFactor*40*elements.length), (int) Math.round (originalRowHeight * zoomFactor*elements.length)));
        table.setRowHeight((int) Math.round (originalRowHeight * zoomFactor));
        rowHeaderTable.setPreferredScrollableViewportSize(new Dimension ((int)Math.round(zoomFactor*150), (int) Math.round(originalRowHeight * zoomFactor*elements.length)));
        rowHeaderTable.setRowHeight((int) Math.round(originalRowHeight* zoomFactor));
        rowHeaderTable.getColumnModel().getColumn(0).setPreferredWidth((int) Math.round (150*zoomFactor));
        scrollPane.validate();
    }

    private void initTable ()
    {
        table = new JTable (new DSMTableModel (elements, entries, dsm));
        if (dsm.getMiscData().getAlgoType() == MatrixData.algorithmTypes.raw)
        {   
            lines = 1;
        }
        originalRowHeight = ((int) Math.round((table.getRowHeight()+8) * lines* zoomFactor));
        table.setRowHeight (originalRowHeight);
        table.setDefaultRenderer(MatrixElement.class, new FirstColBold());
        table.setDefaultRenderer (MatrixEntry.class, new DSMEntryRenderer());
        /*
         * Quelle: http://java-swing-tips.blogspot.de/2012/06/height-of-jtableheader.html
         * Zugriff: 31.3.15, 15:40 Uhr
         */
        table.setTableHeader(new JTableHeader (table.getColumnModel())
            {
                @Override
                public Dimension getPreferredSize()
                {
                    Dimension size = super.getPreferredSize();
                    size.height = (int) (130*zoomFactor+0.5);
                    return size;
                }
            });
        table.getTableHeader().setDefaultRenderer(new HeadBold());
        table.setPreferredSize(new Dimension ((int) Math.round(zoomFactor*40*elements.length), (int) Math.round (originalRowHeight * zoomFactor*elements.length)));

        table.getTableHeader().setReorderingAllowed( false );
        table.setFillsViewportHeight(true);
        table.setShowGrid(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        if (dsm.getElements().length > 0)
        {   table.setColumnSelectionInterval(0,0);
            table.setRowSelectionInterval(0,0);
        }

        table.addMouseListener (new MouseAdapter()
            {
                @Override
                public void mouseClicked (MouseEvent evt)
                {
                    long timeNow = System.currentTimeMillis();
                    int row = table.getSelectedRow();
                    int col = table.getSelectedColumn();
                    selectedRow = row;
                    selectedCol = col;
                    cellClicked (timeNow, evt, row, col);
                }            
            });

        table.getTableHeader().addMouseListener (new MouseAdapter ()
            {
                @Override
                public void mouseClicked (MouseEvent evt)
                {
                    long timeNow = System.currentTimeMillis();
                    int col = table.columnAtPoint(evt.getPoint());
                    //selectedRow = row;
                    selectedCol = col;
                    cellClicked (timeNow, evt, -1, col);
                }
            });

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener(){
                public void valueChanged(ListSelectionEvent e){
                    int row = table.getSelectedRow();
                    int col = table.getSelectedColumn();
                    selectedRow = row;
                    selectedCol = col;
                    DSMGUI.setEntryPanel (row, col);
                }
            });

        table.getColumnModel().getSelectionModel().addListSelectionListener(new ListSelectionListener(){
                public void valueChanged(ListSelectionEvent e){
                    int row = table.getSelectedRow();
                    int col = table.getSelectedColumn();
                    selectedRow = row;
                    selectedCol = col;
                    DSMGUI.setEntryPanel (row, col);
                }
            });

        table.addKeyListener (new KeyListener()
            {
                public void keyPressed(KeyEvent e)
                {rowHeaderTable.setPreferredScrollableViewportSize(new Dimension((int) (150*zoomFactor+0.5), (int)(100*zoomFactor+0.5)));
                    if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    {
                        int row = table.getSelectedRow();
                        int col = table.getSelectedColumn()-1;
                        selectedRow = row;
                        selectedCol = col;
                        DSMGUI.editEntry (row, col);
                    }
                }

                public void keyReleased (KeyEvent e) {}

                public void keyTyped (KeyEvent e) {}
            });      
        table.addMouseWheelListener(new mouseWheelZoomer ());
        table.getTableHeader().addMouseWheelListener(new mouseWheelZoomer ());
    }

    private void initRowHeaderTable ()
    {
        rowHeaderTable = new JTable (new DSMRowHeaderModel (elements));
        rowHeaderTable.setRowHeight(originalRowHeight);
        rowHeaderTable.setDefaultRenderer(MatrixElement.class, new FirstColBold());
        rowHeaderTable.setDefaultRenderer (MatrixEntry.class, new DSMEntryRenderer());
        rowHeaderTable.getTableHeader().setDefaultRenderer(new HeadBold());
        rowHeaderTable.setPreferredScrollableViewportSize(new Dimension((int) (150*zoomFactor+0.5), (int)(100*zoomFactor+0.5)));
        rowHeaderTable.getColumnModel().getColumn(0).setPreferredWidth((int) (150*zoomFactor+0.5));
        //rowHeaderTable.setPreferredSize(new Dimension (150, 800));

        rowHeaderTable.getTableHeader().setReorderingAllowed( false );
        rowHeaderTable.setFillsViewportHeight(true);
        rowHeaderTable.setShowGrid(true);

        rowHeaderTable.setColumnSelectionInterval(0,0);
        if (dsm.getElements().length > 0)
        {
            rowHeaderTable.setRowSelectionInterval(0,0);
        }

        rowHeaderTable.addMouseListener (new MouseAdapter()
            {
                @Override
                public void mouseClicked (MouseEvent evt)
                {
                    long timeNow = System.currentTimeMillis();
                    int row = rowHeaderTable.getSelectedRow();
                    int col = rowHeaderTable.getSelectedColumn()-1;
                    selectedRow = row;
                    selectedCol = col;
                    cellClicked (timeNow, evt, row, col);
                }            
            });

        rowHeaderTable.getTableHeader().addMouseListener (new MouseAdapter ()
            {
                @Override
                public void mouseClicked (MouseEvent evt)
                {
                    long timeNow = System.currentTimeMillis();
                    int col = rowHeaderTable.columnAtPoint(evt.getPoint())-1;
                    //selectedRow = row;
                    selectedCol = col;
                    cellClicked (timeNow, evt, -1, -1);
                }
            });

        rowHeaderTable.getSelectionModel().addListSelectionListener(new ListSelectionListener(){
                public void valueChanged(ListSelectionEvent e){
                    int row = rowHeaderTable.getSelectedRow();
                    int col = rowHeaderTable.getSelectedColumn()-1;
                    selectedRow = row;
                    selectedCol = col;
                    DSMGUI.setEntryPanel (row, col);
                }
            });

        rowHeaderTable.getColumnModel().getSelectionModel().addListSelectionListener(new ListSelectionListener(){
                public void valueChanged(ListSelectionEvent e){
                    int row = rowHeaderTable.getSelectedRow();
                    int col = rowHeaderTable.getSelectedColumn()-1;
                    selectedRow = row;
                    selectedCol = col;
                    DSMGUI.setEntryPanel (row, col);
                }
            });

        rowHeaderTable.addKeyListener (new KeyListener()
            {
                public void keyPressed(KeyEvent e)
                {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    {
                        int row = rowHeaderTable.getSelectedRow();
                        int col = rowHeaderTable.getSelectedColumn()-1;
                        selectedRow = row;
                        selectedCol = col;
                        DSMGUI.editEntry (row, col);
                    }
                }

                public void keyReleased (KeyEvent e) {}

                public void keyTyped (KeyEvent e) {}
            });

        rowHeaderTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        rowHeaderTable.addMouseWheelListener(new mouseWheelZoomer ());
    }

    public void arretTable ()
    {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }

    protected void updateTable ()
    {
        JTableHeader header = table.getTableHeader();
        TableColumnModel columnModel = header.getColumnModel();
        for (int i = 0; i < columnModel.getColumnCount(); ++i)
        {
            columnModel.getColumn(i).setHeaderValue(elements[i]);
        }
    }

    private void cellClicked (long timeNow, MouseEvent evt, int row, int col)
    {
        if (evt.getClickCount() > 1 || 
        (((timeNow - lastClick) < Conf.getConf().getIntEntry("DoubleClickTime")) && (Math.sqrt(Math.pow(lastX - evt.getX(), 2)+(lastY - evt.getY()))) < Conf.getConf().getIntEntry("DoubleClickSpace")))
        {
            if (Conf.getConf().isTesting()) System.out.println ("Double-Click");    
            selectedRow = row;
            selectedCol = col;
            DSMGUI.editEntry (row, col);
        }
        else
        {
            if (Conf.getConf().isTesting()) System.out.println ("Single-Click");
            lastClick = timeNow;
            lastX = evt.getX();
            lastY = evt.getY();
            selectedRow = row;
            selectedCol = col;
            DSMGUI.setEntryPanel (row, col);
        }
    }

    public int getSelectedRow()
    {
        if (Conf.getConf().isTesting()) System.out.println ("Selected Column: " + table.getSelectedRow());
        //return table.getSelectedRow();
        return selectedRow;
    }

    public int getSelectedColumn()
    {
        if (Conf.getConf().isTesting()) System.out.println ("Selected Column: " + table.getSelectedColumn());
        //return table.getSelectedColumn();
        return selectedCol;
    }

    public void setSelectedCell (int row, int col)
    {
        selectedRow = Math.min (row, dsm.getElements().length-1);
        selectedCol = Math.min (col, dsm.getElements().length-1);
        try
        {
            DSMGUI.setEntryPanel(row, col);
        }
        catch (Exception ex)
        {
            if (Conf.getConf().isTesting())
            {
                System.out.println (ex);
            }
        }
    }

    public void printMatrix ()
    {
        try
        {
            table.print();//JTable.PrintMode.NORMAL);
        }
        catch (Exception ex)
        {
            System.err.println (ex);
        }
    }

    /**
     * Beschreiben Sie hier die Klasse DSMTableModel.
     * 
     * @author Stefan Hildebrand
     * @version 0.1
     * 
     * Quelle: 
     * http://www.java-forum.org/bilder-gui-und-was-damit-zusammenhaengt/
     * 7035-jtable-teil-2-kommen-daten-tabelle.html
     */

    public class DSMTableModel implements TableModel//extends AbstractTableModel// 
    {
        private MatrixElement[] elements;
        private MatrixEntry[][] entries;
        private DSM dsm;

        public DSMTableModel (MatrixElement[] elements, MatrixEntry[][] entries, DSM dsm)
        {
            this.elements = elements;
            this.entries = entries;
            this.dsm = dsm;
        }

        @Override
        public int getColumnCount ()
        {
            return elements.length;
        }

        @Override
        public int getRowCount()
        {
            return elements.length;
        }

        @Override
        public String getColumnName (int columnIndex)
        {
            //if (columnIndex == 0) return "===";
            return elements[columnIndex].getName();
        }

        @Override
        public Object getValueAt (int rowIndex, int columnIndex)
        {
            //if (columnIndex == 0) return elements[rowIndex];
            return entries[rowIndex][columnIndex];
        }

        @Override
        public Class getColumnClass (int columnIndex)
        {
            //if (columnIndex == 0) return DSMElement.class;
            return MatrixEntry.class;
        }

        @Override
        public boolean isCellEditable (int rowIndex, int columnIndex)
        {
            //TODO
            return false;
        }

        @Override
        public void setValueAt (Object aValue, int rowIndex, int columnIndex)
        {
            entries[rowIndex][columnIndex] = (MatrixEntry) aValue;
            dsm.setEntry(rowIndex, columnIndex, (MatrixEntry) aValue);
        }

        @Override
        public void addTableModelListener (TableModelListener I)
        {
            //TODO
        }

        @Override
        public void removeTableModelListener (TableModelListener I)
        {
            //TODO
        }
    }

    public class DSMRowHeaderModel implements TableModel
    {
        private MatrixElement[] elements;

        public DSMRowHeaderModel (MatrixElement[] elements)
        {
            this.elements = elements;
        }

        @Override
        public int getColumnCount ()
        {
            return 1;// elements.length+1;
        }

        @Override
        public int getRowCount()
        {
            return elements.length;
        }

        @Override
        public String getColumnName (int columnIndex)
        {
            return "===";
        }

        @Override
        public Object getValueAt (int rowIndex, int columnIndex)
        {
            return elements[rowIndex];
        }

        @Override
        public Class getColumnClass (int columnIndex)
        {
            return MatrixElement.class;
        }

        @Override
        public boolean isCellEditable (int rowIndex, int columnIndex)
        {
            //TODO
            return false;
        }

        @Override
        public void setValueAt (Object aValue, int rowIndex, int columnIndex)
        {
            elements [rowIndex] = (MatrixElement) aValue;
        }

        @Override
        public void addTableModelListener (TableModelListener I)
        {
            //TODO
        }

        @Override
        public void removeTableModelListener (TableModelListener I)
        {
            //TODO
        }
    }

    /*Quelle: http://www.coderanch.com/t/337647/GUI/java/bold-font-row-JTable*/ 

    class FirstColBold extends DefaultTableCellRenderer 
    {  
        public Component getTableCellRendererComponent(JTable table,   
        Object value, boolean isSelected, boolean hasFocus, int row, int column) 
        {  
            MatrixElement element = (MatrixElement) value;
            JTextPane parent = new JTextPane();
            StyledDocument doc = parent.getStyledDocument();
            Style def = StyleContext.getDefaultStyleContext().
                getStyle(StyleContext.DEFAULT_STYLE);

            Style regular = doc.addStyle("regular", def);
            StyleConstants.setFontFamily(def, "SansSerif");
            StyleConstants.setFontSize(def, (int) curFontSize);


            Style bold = doc.addStyle("bold", regular);
            StyleConstants.setBold(bold, true);
            StyleConstants.setFontSize(bold, curFontSize);
            StyleConstants.setAlignment(bold, StyleConstants.ALIGN_CENTER);

            parent.setParagraphAttributes(bold,true);
            try
            {    
                doc.insertString (doc.getLength(), element.getStringRepresentation(), doc.getStyle("bold"));
            }
            catch (BadLocationException BLE)
            {
                if (Conf.getConf().isTesting())
                {
                    BLE.printStackTrace();
                }
            }

            createBorder(parent, row, (row == selectedRow));

            return parent;  
        }

        private void createBorder (JComponent parent, int row, boolean selected)
        {
            boolean cBorder = clusterBorder(row);
            boolean zBorder = cycleBorder(row);

            Color clusterBorderColor = Color.decode ("#" + Conf.getConf().getEntry("clusterBorderColor"));
            int clusterBorderThickness = Conf.getConf().getIntEntry("clusterBorderThickness");

            Color cycleBorderColor = Color.decode ("#" + Conf.getConf().getEntry("cycleBorderColor"));
            int cycleBorderThickness = Conf.getConf().getIntEntry("cycleBorderThickness");

            parent.setBorder (BorderFactory.createEmptyBorder());

            if (dsm.getElementInLine(row).getInterfaceDriver())
            {
                Color iDriverColor = Color.decode ("#" + Conf.getConf().getEntry("iDriverTextColor"));
                // parent.setBackground(backgroundColor);
                //parent.setForeground(Util.foregroundColorToBackground(backgroundColor));
                parent.setBorder(BorderFactory.createLineBorder(iDriverColor, Conf.getConf().getIntEntry("BorderThickness")));
            }

            if (cBorder)
            {
                Border lowerBorder = BorderFactory.createMatteBorder(0, 0, clusterBorderThickness, 0, clusterBorderColor);
                parent.setBorder (BorderFactory.createCompoundBorder(lowerBorder, parent.getBorder()));
            }
            if (zBorder)
            {
                Border lowerBorder = BorderFactory.createMatteBorder(0, 0, cycleBorderThickness, 0, cycleBorderColor);
                parent.setBorder (BorderFactory.createCompoundBorder(lowerBorder, parent.getBorder()));
            }

            if (selected)
            {
                Color selectColor = Color.decode ("#" + Conf.getConf().getEntry("selectBorderColor"));
                Border selectionBorder = BorderFactory.createLineBorder(selectColor, Conf.getConf().getIntEntry("selectBorderThickness"));
                parent.setBorder (BorderFactory.createCompoundBorder(selectionBorder, parent.getBorder()));
            }
        }

        /**
         * Quelle: http://docs.oracle.com/javase/tutorial/displayCode.html?code=http://docs.oracle.com/javase/tutorial/uiswing/examples/components/TextSamplerDemoProject/src/components/TextSamplerDemo.java
         * Zugriff: 9.3.15, 20:10 Uhr
         */
        protected void addStylesToDocument(StyledDocument doc) 
        {
            //Initialize some styles.
            Style def = StyleContext.getDefaultStyleContext().
                getStyle(StyleContext.DEFAULT_STYLE);

            Style regular = doc.addStyle("regular", def);
            StyleConstants.setFontFamily(def, "SansSerif");

            Style s = doc.addStyle("italic", regular);
            StyleConstants.setItalic(s, true);

            s = doc.addStyle("bold", regular);
            StyleConstants.setBold(s, true);
            StyleConstants.setAlignment(s, StyleConstants.ALIGN_CENTER);

            s = doc.addStyle("small", regular);
            StyleConstants.setFontSize(s, 10);

            s = doc.addStyle("large", regular);
            StyleConstants.setFontSize(s, 16);
        }

    }

    class DSMEntryRenderer extends DefaultTableCellRenderer
    {
        public Component getTableCellRendererComponent (JTable table, 
        Object value, boolean isSelected, boolean hasFocus, int row, int column)
        {
            JLabel retLabel = new JLabel();
            retLabel.setLayout (new GridLayout (1, 0));

            JTextPane contentLabel = new JTextPane();
            StyledDocument doc = contentLabel.getStyledDocument();
            SimpleAttributeSet center = new SimpleAttributeSet();
            StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
            doc.setParagraphAttributes(0, doc.getLength(), center, false);
            contentLabel.setFont (new Font ("Arial", 0, curFontSize));

            contentLabel.setOpaque(true);
            if (value != null)
            {
                MatrixEntry val = (MatrixEntry) value;
                Color backgroundColor = Rendering.getBackgroundColor (val, row, column);
                Color foregroundColor = Rendering.getForegroundColor (val, row, column);
                contentLabel.setBackground (backgroundColor);
                contentLabel.setForeground (foregroundColor);
                /**Das alles sollte parametrisiert werden (Grenzen für Farben und Farben in Config-Datei auslagern**/
                if (val.getValue() == Conf.getConf().getDoubleEntry("defRel"))
                {
                    contentLabel.setText (Conf.getConf().getEntry("defText"));
                    contentLabel.setFont(contentLabel.getFont().deriveFont(Font.BOLD));  
                }
                else
                {
                    contentLabel.setFont(contentLabel.getFont().deriveFont(Font.PLAIN));
                    contentLabel.setText((val.getStringRepresentation()));
                    retLabel.setToolTipText(val.getDescription()); 
                }
                if (row == column)
                {
                    contentLabel.setText ("");
                    retLabel.setToolTipText (null);
                }
                retLabel.setBorder(BorderFactory.createLineBorder (contentLabel.getBackground(), 1));

                createBorders(row, column, retLabel, val);
            }
            else
            {
                contentLabel.setText ("");
            }

            retLabel.add(contentLabel);
            return retLabel;
        }

        private void createBorders (int row, int column, JLabel retLabel, MatrixEntry val)
        {
            boolean[] cBorders = clusterBorders(row, column);
            Color clusterBorderColor = Color.decode ("#" + Conf.getConf().getEntry("clusterBorderColor"));
            int clusterBorderThickness = Conf.getConf().getIntEntry("clusterBorderThickness");

            boolean[] zBorders = cycleBorders(row, column);
            Color cycleBorderColor = Color.decode ("#" + Conf.getConf().getEntry("cycleBorderColor"));
            int cycleBorderThickness = Conf.getConf().getIntEntry("cycleBorderThickness");

            Color selectColor = Color.decode ("#" + Conf.getConf().getEntry("selectBorderColor"));
            int selectBorderThickness = Conf.getConf().getIntEntry("selectBorderThickness");

            if (dsm.getElementInLine(row).getInterfaceDriver() && !dsm.getElementInColumn(column).getInterfaceDriver() &&  val.getValue() > 0)
            {
                Color warningColor = Color.decode ("#" + Conf.getConf().getEntry("warningColor"));
                retLabel.setBorder(BorderFactory.createLineBorder(warningColor, Conf.getConf().getIntEntry("BorderThickness")/2));
            }
            else
            {
                retLabel.setBorder (BorderFactory.createEmptyBorder());
            }

            createBorders (retLabel, cBorders, clusterBorderColor, clusterBorderThickness);
            createBorders (retLabel, zBorders, cycleBorderColor, cycleBorderThickness);            

            if (row == selectedRow)
            {
                Border lowerBorder = BorderFactory.createMatteBorder(0, 0, selectBorderThickness, 0, selectColor);
                retLabel.setBorder (BorderFactory.createCompoundBorder(lowerBorder, retLabel.getBorder()));
                Border upperBorder = BorderFactory.createMatteBorder(selectBorderThickness, 0, 0, 0, selectColor);
                retLabel.setBorder (BorderFactory.createCompoundBorder(upperBorder, retLabel.getBorder()));
            }
            if (column == selectedCol)
            {
                Border rightBorder = BorderFactory.createMatteBorder(0, 0, 0, selectBorderThickness, selectColor);
                retLabel.setBorder (BorderFactory.createCompoundBorder(rightBorder, retLabel.getBorder()));
                Border leftBorder = BorderFactory.createMatteBorder(0, selectBorderThickness, 0, 0, selectColor);
                retLabel.setBorder (BorderFactory.createCompoundBorder(leftBorder, retLabel.getBorder()));
            }
        }

        private void createBorders (JLabel retLabel, boolean[] borders, Color borderColor, int borderThickness)
        {
            if (borders[0])
            {
                Border lowerBorder = BorderFactory.createMatteBorder(0, 0, borderThickness, 0, borderColor);
                retLabel.setBorder (BorderFactory.createCompoundBorder(lowerBorder, retLabel.getBorder()));
            }
            if (borders[1])
            {
                Border rightBorder = BorderFactory.createMatteBorder(0, 0, 0, borderThickness, borderColor);
                retLabel.setBorder (BorderFactory.createCompoundBorder(rightBorder, retLabel.getBorder()));
            }
            if (borders[2])
            {
                Border upperBorder = BorderFactory.createMatteBorder(borderThickness, 0, 0, 0, borderColor);
                retLabel.setBorder (BorderFactory.createCompoundBorder(upperBorder, retLabel.getBorder()));
            }
            if (borders[3])
            {
                Border leftBorder = BorderFactory.createMatteBorder(0, borderThickness, 0, 0, borderColor);
                retLabel.setBorder (BorderFactory.createCompoundBorder(leftBorder, retLabel.getBorder()));
            }
        }
    }

    /*Quelle: http://de.comp.lang.java.narkive.com/tMyUkHKk/tabellenkopf-formatieren*/
    class HeadBold extends DefaultTableCellRenderer 
    {
        public Component getTableCellRendererComponent (JTable table, 
        Object value, boolean isSelected, boolean hasFocus, int row, int column)
        {
            rotateLabel parent = new rotateLabel(rotateLabel.Direction.VERTICAL_UP);
            parent.setBorder (BorderFactory.createRaisedSoftBevelBorder());
            parent.setHorizontalAlignment(SwingConstants.CENTER);
            parent.setVerticalAlignment(SwingConstants.CENTER);

            parent.setText (elements[column].getName());
            parent.setFont (new Font ("Arial", 0, curFontSize));
            parent.setFont(parent.getFont().deriveFont(Font.BOLD));  

            createBorder (parent, column, (column == selectedCol));

            return parent;
        }

        private void createBorder (JComponent parent, int col, boolean selected)
        {
            boolean cBorder = clusterBorder(col);
            boolean zBorder = cycleBorder(col);

            Color clusterBorderColor = Color.decode ("#" + Conf.getConf().getEntry("clusterBorderColor"));
            int clusterBorderThickness = Conf.getConf().getIntEntry("clusterBorderThickness");

            Color cycleBorderColor = Color.decode ("#" + Conf.getConf().getEntry("cycleBorderColor"));
            int cycleBorderThickness = Conf.getConf().getIntEntry("cycleBorderThickness");

            if (dsm.getElementInColumn(col).getInterfaceDriver())
            {
                Color iDriverColor = Color.decode ("#" + Conf.getConf().getEntry("iDriverTextColor"));
                // parent.setBackground(backgroundColor);
                //parent.setForeground(Util.foregroundColorToBackground(backgroundColor));
                parent.setBorder(BorderFactory.createLineBorder(iDriverColor, Conf.getConf().getIntEntry("BorderThickness")));
            }

            if (cBorder)
            {
                Border rightBorder = BorderFactory.createMatteBorder(0, 0, 0, clusterBorderThickness, clusterBorderColor);
                parent.setBorder (BorderFactory.createCompoundBorder(rightBorder, parent.getBorder()));
            }

            if (zBorder)
            {
                Border rightBorder = BorderFactory.createMatteBorder(0, 0, 0, cycleBorderThickness, cycleBorderColor);
                parent.setBorder (BorderFactory.createCompoundBorder(rightBorder, parent.getBorder()));
            }

            if (selected)
            {
                Color selectColor = Color.decode ("#" + Conf.getConf().getEntry("selectBorderColor"));
                Border selectionBorder = BorderFactory.createLineBorder(selectColor, Conf.getConf().getIntEntry("selectBorderThickness"));
                parent.setBorder (BorderFactory.createCompoundBorder(selectionBorder, parent.getBorder()));
            }
        }
    }
}
