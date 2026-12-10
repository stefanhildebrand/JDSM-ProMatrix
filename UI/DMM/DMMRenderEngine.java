package UI.DMM;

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
 * Diese Klasse verarbeitet eine gegebene DMM zu einem menschenlesbaren Java-Grafik-Objekt,
 * das bequem innerhalb eines Fensters angezeigt werden kann.
 * 
 * @author Stefan Hildebrand 
 * @version seit 0.4.7.1
 */
public class DMMRenderEngine extends JPanel
{
    private DMM dmm;
    private DMMGUI gui;

    //private String[] names;
    private MatrixElement[] elementsInLines;
    private MatrixElement[] elementsInColumns;
    //private DSMEntry [][] entries;

    //private JPanel rightArrow;
    //private JPanel downArrow;

    private JTable table;
    int lines = 1;

    private JSlider zoomSlider;
    private int defFontSize = 12;
    private double zoomFactor = 1.0;
    private int curFontSize = (int) (defFontSize * zoomFactor + 0.5);
    private int originalRowHeight;

    JScrollPane scrollPane;

    private JTable rowHeaderTable;

    private JButton upperLeftCorner; 

    private long lastClick = 0;
    private int lastX = 0;
    private int lastY = 0;

    private int selectedRow;
    private int selectedCol;

    public DMMRenderEngine (DMM dmm, DMMGUI guii)
    {
        super();
        this.dmm = dmm;
        this.gui = guii;
        this.setLayout (new BorderLayout ());

        elementsInColumns = new MatrixElement[dmm.getColumnCount()];
        for (int i = 0; i < elementsInColumns.length; ++i)
        {
            elementsInColumns[i] = dmm.getElementInColumn(i);
        }
        elementsInLines = new MatrixElement[dmm.getLineCount()];
        for (int i = 0; i < elementsInLines.length; ++i)
        {
            elementsInLines[i] = dmm.getElementInLine(i);
        }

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

        /*rightArrow = new JPanel();
        JLabel rightLabel = new JLabel ("... hängt ab von ...");
        rightLabel.setIcon(new ImageIcon(new ImageIcon (Util.iconPath() + Conf.getConf().getEntry("RightArrow")).getImage().
        getScaledInstance(Conf.getConf().getIntEntry("ArrowWidth"), Conf.getConf().getIntEntry("ArrowHeight"), Image.SCALE_SMOOTH)));
        rightLabel.setIconTextGap(-1*((int) (Conf.getConf().getIntEntry("ArrowWidth")/2.0)+100));
        rightLabel.setForeground (Color.WHITE);
        rightArrow.add (rightLabel);

        downArrow = new JPanel();
        downArrow.add (new JIconButton (Util.iconPath() +Conf.getConf().getEntry ("DownArrow")));
        downArrow.add (new JLabel ("... beeinflusst ...")); 
        downArrow = new JPanel();
        String downString = "... beeinflusst ...";
        downString = verticalText (downString);
        JLabel downLabel = new JLabel (downString);
        downLabel.setIcon(new ImageIcon(new ImageIcon (Util.iconPath() + Conf.getConf().getEntry("DownArrow")).getImage().
        getScaledInstance(Conf.getConf().getIntEntry("ArrowHeight"), (int)(Conf.getConf().getIntEntry("ArrowWidth")*2.0/3.0), Image.SCALE_SMOOTH)));
        downLabel.setIconTextGap(-1*((int) (Conf.getConf().getIntEntry("ArrowHeight")/2.0)+4));
        downLabel.setForeground (Color.WHITE);
        downArrow.add (downLabel);*/

        //this.setLayout (new BorderLayout());
        this.add (scrollPane, BorderLayout.CENTER);
        //this.add (rightArrow, BorderLayout.PAGE_START);
        //this.add (downArrow, BorderLayout.LINE_START);

        setZoomSlider();

        this.setPreferredSize (new Dimension (800, 800));
        /**
         * Hier steht, ob die Tabelle immer gescrollt oder immer geschrumpft wird!!!!
         */
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        this.setVisible(true);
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

        JPanel zoomContentPane = new JPanel();
        zoomContentPane.setLayout (new BoxLayout (zoomContentPane, BoxLayout.LINE_AXIS));

        JLabel zoomLabel = new JLabel ("Zoom: ");

        JPanel zoomPanel = new JPanel();
        zoomPanel.setLayout (new BoxLayout (zoomPanel, BoxLayout.LINE_AXIS));

        zoomPanel.add (zoomLabel);//, BorderLayout.LINE_START);
        zoomPanel.add (zoomSlider);//, BorderLayout.LINE_END);

        zoomPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        //rightArrow.add (Box.createHorizontalGlue());
        //rightArrow.add (zoomPanel);//, BorderLayout.LINE_END);
        //bottomLine.add (zoomPanel, BorderLayout.LINE_START);     

        zoomContentPane.add (Box.createHorizontalGlue());
        zoomContentPane.add(zoomPanel);

        this.add (zoomContentPane, BorderLayout.PAGE_START);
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
        zoomFactor = zoomSlider.getValue()/10.0;
        curFontSize = (int) Math.round(defFontSize * zoomFactor);
        //table.firePropertyChange("zoom", oldZoomFactor, zoomFactor);
        table.setPreferredSize(new Dimension ((int) Math.round(zoomFactor*40*elementsInColumns.length), (int) Math.round (originalRowHeight * zoomFactor*elementsInLines.length)));
        table.setRowHeight((int) Math.round (originalRowHeight * zoomFactor));
        //table.validate();
        rowHeaderTable.setPreferredScrollableViewportSize(new Dimension ((int)Math.round(zoomFactor*150), (int) Math.round(originalRowHeight * zoomFactor*elementsInLines.length)));
        rowHeaderTable.setRowHeight((int) Math.round(originalRowHeight * zoomFactor));
        rowHeaderTable.getColumnModel().getColumn(0).setPreferredWidth((int) Math.round (150*zoomFactor));
        //rowHeaderTable.validate();
        scrollPane.validate();
    }

    private void initTable ()
    {
        table = new JTable (new DMMTableModel (dmm));
        originalRowHeight = ((int) Math.round((table.getRowHeight()+8) * lines* zoomFactor));
        table.setRowHeight (originalRowHeight);
        table.setDefaultRenderer(MatrixElement.class, new FirstColBold());
        table.setDefaultRenderer (MatrixEntry.class, new DMMEntryRenderer());
        //table.getTableHeader().setDefaultRenderer(new DMMHeadBold());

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
        table.getTableHeader().setDefaultRenderer(new DMMHeadBold());

        table.setPreferredSize(new Dimension ((int) Math.round(zoomFactor*40*elementsInColumns.length), (int) Math.round (originalRowHeight * zoomFactor*elementsInLines.length)));

        //Dimension prefSize = new Dimension (130*Core.getColumnCount(), table.getRowHeight()*Core.getLineCount());
        //table.setPreferredScrollableViewportSize(prefSize);
        //table.setPreferredSize (prefSize);
        //table.setSize (prefSize);
        /*for (int i = 0; i < Core.getColumnCount(); ++i)
        {
        table.getColumnModel().getColumn(i).setPreferredWidth(180);
        }*/
        table.getTableHeader().setReorderingAllowed( false );
        table.setFillsViewportHeight(true);
        table.setShowGrid(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        if (dmm.getColumnCount() > 0)
        {
            table.setColumnSelectionInterval(0,0);
        }

        if (dmm.getLineCount() > 0)
        {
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
                    cellClicked (timeNow, evt, -1, col);
                }
            });

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener(){
                public void valueChanged(ListSelectionEvent e){
                    int row = table.getSelectedRow();
                    int col = table.getSelectedColumn();
                    gui.setEntryPanel (row, col);
                }
            });

        table.getColumnModel().getSelectionModel().addListSelectionListener(new ListSelectionListener(){
                public void valueChanged(ListSelectionEvent e){
                    int row = table.getSelectedRow();
                    int col = table.getSelectedColumn();
                    gui.setEntryPanel (row, col);
                }
            });

        table.addKeyListener (new KeyListener()
            {
                public void keyPressed(KeyEvent e)
                {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    {
                        int row = table.getSelectedRow();
                        int col = table.getSelectedColumn()-1;
                        gui.editEntry (row, col);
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
        rowHeaderTable = new JTable (new DMMRowHeaderModel (dmm));
        rowHeaderTable.setRowHeight(originalRowHeight);//(rowHeaderTable.getRowHeight() +2) * lines);
        rowHeaderTable.setDefaultRenderer(MatrixElement.class, new FirstColBold());
        //rowHeaderTable.setDefaultRenderer (DSMEntry.class, new DMMEntryRenderer());
        rowHeaderTable.getTableHeader().setDefaultRenderer(new DMMHeadBold());
        rowHeaderTable.setPreferredScrollableViewportSize(new Dimension(150, 100));
        rowHeaderTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        //rowHeaderTable.setPreferredSize(new Dimension (150, 800));

        rowHeaderTable.getTableHeader().setReorderingAllowed( false );
        rowHeaderTable.setFillsViewportHeight(true);
        rowHeaderTable.setShowGrid(true);

        rowHeaderTable.setColumnSelectionInterval(0,0);
        if (dmm.getLineCount() > 0)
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
                    cellClicked (timeNow, evt, -1, col);
                }
            });

        rowHeaderTable.getSelectionModel().addListSelectionListener(new ListSelectionListener(){
                public void valueChanged(ListSelectionEvent e){
                    int row = rowHeaderTable.getSelectedRow();
                    int col = rowHeaderTable.getSelectedColumn()-1;
                    gui.setEntryPanel (row, col);
                }
            });

        rowHeaderTable.getColumnModel().getSelectionModel().addListSelectionListener(new ListSelectionListener(){
                public void valueChanged(ListSelectionEvent e){
                    int row = rowHeaderTable.getSelectedRow();
                    int col = rowHeaderTable.getSelectedColumn()-1;
                    gui.setEntryPanel (row, col);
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
                        gui.editEntry (row, col);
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
            columnModel.getColumn(i).setHeaderValue(dmm.getElementInColumn(i));
            //columnModel.getColumn(i).repaint();
        }
        ((AbstractTableModel) (table.getModel())).fireTableDataChanged();
        ((AbstractTableModel) (rowHeaderTable.getModel())).fireTableDataChanged();
    }

    public DMMTableModel getTableModel ()
    {
        return (DMMTableModel) table.getModel();
    }

    public TableColumnModel getColumnHeaderModel ()
    {
        return table.getTableHeader().getColumnModel();
    }

    private void cellClicked (long timeNow, MouseEvent evt, int row, int col)
    {
        if (evt.getClickCount() > 1 || 
        (((timeNow - lastClick) < Conf.getConf().getIntEntry("DoubleClickTime")) && (Math.sqrt(Math.pow(lastX - evt.getX(), 2)+(lastY - evt.getY()))) < Conf.getConf().getIntEntry("DoubleClickSpace")))
        {
            if (Conf.getConf().isTesting()) System.out.println ("Double-Click");    
            selectedRow = row;
            selectedCol = col;
            gui.editEntry (row, col);
        }
        else
        {
            if (Conf.getConf().isTesting()) System.out.println ("Single-Click");
            lastClick = timeNow;
            lastX = evt.getX();
            lastY = evt.getY();
            selectedRow = row;
            selectedCol = col;
            gui.setEntryPanel (row, col);
        }
    }

    public void setSelectedCell (int row, int col)
    {
        selectedRow = Math.min (row, dmm.getLineCount()-1);
        selectedCol = Math.min (col, dmm.getColumnCount()-1);
        try
        {
            gui.setEntryPanel(row, col);
        }
        catch (Exception ex)
        {
            if (Conf.getConf().isTesting())
            {
                System.out.println (ex);
            }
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

    public void printDMM ()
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

    public class DMMTableModel extends AbstractTableModel implements TableModel
    {
        private DMM dmm;

        public DMMTableModel (DMM dmm)
        {
            this.dmm = dmm;
        }

        @Override
        public int getColumnCount ()
        {
            return dmm.getColumnCount();
        }

        @Override
        public int getRowCount() { return dmm.getLineCount(); }

        @Override
        public String getColumnName (int columnIndex)
        {
            return dmm.getElementInColumn(columnIndex).getName();
        }

        @Override
        public Object getValueAt (int rowIndex, int columnIndex)
        {
            return dmm.getEntry(rowIndex, columnIndex);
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
            return false;
        }

        @Override
        public void setValueAt (Object aValue, int rowIndex, int columnIndex)
        {
            dmm.setEntry(rowIndex, columnIndex, (MatrixEntry) aValue);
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

    public class DMMRowHeaderModel extends AbstractTableModel implements TableModel
    {
        DMM dmm;

        public DMMRowHeaderModel (DMM dmm)
        {
            this.dmm = dmm;
        }

        @Override
        public int getColumnCount ()
        {
            return 1;// elements.length+1;
        }

        @Override
        public int getRowCount() {return dmm.getLineCount();}

        @Override
        public String getColumnName (int columnIndex)
        {
            return "===";
        }

        @Override
        public Object getValueAt (int rowIndex, int columnIndex)
        {
            return dmm.getElementInLine(rowIndex);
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
            //dmm.setElementInLine(rowIndex, (MatrixElement) aValue);
            //elements [rowIndex] = (DSMElement) aValue;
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
            //addStylesToDocument (doc);
            Style def = StyleContext.getDefaultStyleContext().
                getStyle(StyleContext.DEFAULT_STYLE);

            Style regular = doc.addStyle("regular", def);
            StyleConstants.setFontFamily(def, "SansSerif");
            StyleConstants.setFontSize(def, (int) curFontSize);
            //Style s = doc.addStyle("italic", regular);
            //StyleConstants.setItalic(s, true);

            Style s = doc.addStyle("bold", regular);
            StyleConstants.setBold(s, true);
            StyleConstants.setAlignment(s, StyleConstants.ALIGN_CENTER);
            StyleConstants.setFontSize(s, curFontSize);
            //s = doc.addStyle("small", regular);
            //StyleConstants.setFontSize(s, 10);

            //s = doc.addStyle("large", regular);
            //StyleConstants.setFontSize(s, 16);
            parent.setParagraphAttributes(s,true);
            //String[] initStyles = {"regular", "italic", "bold", "small", "large", "button",  "icon"};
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
            /*parent.setLineWrap(true);
            parent.setWrapStyleWord(true);
            parent.setEditable(false);
             */

            //parent.setPreferredSize(new Dimension (200, 60));
            //JScrollPane ret = new JScrollPane (parent);
            //ret.setBorder(BorderFactory.createEmptyBorder());
            //parent.setBorder(BorderFactory.createEmptyBorder());

            return parent;  
        }

        private void createBorder (JComponent parent, int row, boolean selected)
        {
            //boolean cBorder = Core.clusterBorder(row);

            //Color clusterBorderColor = Color.decode ("#" + Conf.getConf().getEntry("clusterBorderColor"));
            //int clusterBorderThickness = Conf.getConf().getIntEntry("clusterBorderThickness");

            parent.setBorder (BorderFactory.createEmptyBorder());

            if (dmm.getElementInLine(row).getInterfaceDriver())
            {
                Color iDriverColor = Color.decode ("#" + Conf.getConf().getEntry("iDriverTextColor"));
                // parent.setBackground(backgroundColor);
                //parent.setForeground(Util.foregroundColorToBackground(backgroundColor));
                parent.setBorder(BorderFactory.createLineBorder(iDriverColor, Conf.getConf().getIntEntry("BorderThickness")));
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

    class DMMEntryRenderer extends DefaultTableCellRenderer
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
                Color backgroundColor = Rendering.getBackgroundColor (val);
                Color foregroundColor = Rendering.getForegroundColor (val);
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
                /*if (row == column)
                {
                contentLabel.setText ("");
                retLabel.setToolTipText (null);
                }*/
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
            Color selectColor = Color.decode ("#" + Conf.getConf().getEntry("selectBorderColor"));
            int selectBorderThickness = Conf.getConf().getIntEntry("selectBorderThickness");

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
    }

    /*Quelle: http://de.comp.lang.java.narkive.com/tMyUkHKk/tabellenkopf-formatieren*/
    class DMMHeadBold extends DefaultTableCellRenderer 
    {
        public Component getTableCellRendererComponent (JTable table, 
        Object value, boolean isSelected, boolean hasFocus, int row, int column)
        {
            //JLabel parent = new JLabel();
            rotateLabel parent = new rotateLabel(rotateLabel.Direction.VERTICAL_UP);
            parent.setBorder (BorderFactory.createRaisedSoftBevelBorder());
            parent.setHorizontalAlignment(SwingConstants.CENTER);
            parent.setVerticalAlignment(SwingConstants.CENTER);

            parent.setText (dmm.getElementInColumn(column).getName());
            parent.setFont (new Font ("Arial", 0, curFontSize));
            parent.setFont(parent.getFont().deriveFont(Font.BOLD));  

            createBorder (parent, column, (column == selectedCol));

            return parent;
        }

        private void createBorder (JComponent parent, int col, boolean selected)
        {
            if (dmm.getElementInColumn(col).getInterfaceDriver())
            {
                Color iDriverColor = Color.decode ("#" + Conf.getConf().getEntry("iDriverTextColor"));
                // parent.setBackground(backgroundColor);
                //parent.setForeground(Util.foregroundColorToBackground(backgroundColor));
                parent.setBorder(BorderFactory.createLineBorder(iDriverColor, Conf.getConf().getIntEntry("BorderThickness")));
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
