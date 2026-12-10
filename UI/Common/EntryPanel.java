package UI.Common;

import javax.swing.*;
import java.awt.*;

import Datastructure.*;
import Util.*;



/**
 * Beschreiben Sie hier die Klasse EditPanel.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class EntryPanel extends ObjectPanel
{    
    private JLabel relVal;
    private JLabel rowLabel;
    private JLabel colLabel;
    
    private String[][] values;
    
    private boolean dsm;
    
    public EntryPanel (GUIInterface gui, Matrix matrix, int row, int col, boolean dsm)
    {
        super (gui, matrix, row, col, matrix.getEntry (row, col));
        
        this.dsm = dsm;
        //object = Core.getEntry(row,col);
        values = Conf.getConf().getValues();

        initPanel();
    }
        
    protected void initPanel()
    {    
        bBar = new EntryButtonBar (this);
        super.initPanel(false);
        initElems();

        add (new JSeparator (SwingConstants.HORIZONTAL));
        
        this.add (objectPanel);
        objectPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(Box.createVerticalGlue());
        this.add(Box.createVerticalGlue());
        
        
        add (new JSeparator (SwingConstants.HORIZONTAL));
        
        this.add (rowLabel);
        rowLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(Box.createVerticalGlue());
        this.add(Box.createVerticalGlue());
        
        add (new JSeparator (SwingConstants.HORIZONTAL));

        
        this.add (colLabel);
        colLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(Box.createVerticalGlue());
        this.add(Box.createVerticalGlue());
        
        add (new JSeparator (SwingConstants.HORIZONTAL));
                
        this.add (annotations);
        annotations.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        this.add(Box.createVerticalGlue());
        this.add(Box.createVerticalGlue());
        this.add(Box.createVerticalGlue());
    }
    
    protected void initObj ()
    {
        super.initObj(false);
        super.initObjDescript();
                   
        relVal = new JLabel ("" + ((MatrixEntry) object).getValue(), JLabel.CENTER);
        if (dsm)
        {
            relVal.setForeground (Rendering.getForegroundColor (((MatrixEntry) object), row, col));//(Color.decode ("#"+Conf.getConf().getEntry("textColor")));
        }
        else
        {
            relVal.setForeground (Rendering.getForegroundColor (((MatrixEntry) object)));
        }
        if (Conf.getConf().isTesting()) System.out.println (Conf.getConf().getEntry("textColor") + Color.decode ("0x"+Conf.getConf().getEntry("textColor")));
        if (dsm)
        {
            relVal.setBackground(Rendering.getBackgroundColor (((MatrixEntry) object), row, col));//(Util.colorFromValue(values, entry.getValue()));
        }
        else
        {
            relVal.setBackground(Rendering.getBackgroundColor (((MatrixEntry) object)));
        }
       
        relVal.setOpaque (true);
        Font buttonFont = new Font (relVal.getFont().getName(), Font.BOLD, /*relVal.getFont().getSize()*/ 28);
        relVal.setFont (buttonFont);
        
        if (dsm && (matrix.getElementInLine(row).getInterfaceDriver() && !matrix.getElementInColumn(col).getInterfaceDriver() &&  ((MatrixEntry) object).getValue() > 0))
        {
            Color warningColor = Color.decode ("#" + Conf.getConf().getEntry("warningColor"));
            relVal.setBorder(BorderFactory.createLineBorder(warningColor, Conf.getConf().getIntEntry("BorderThickness")));
        }
        else
        {
            relVal.setBorder(BorderFactory.createRaisedBevelBorder());//.createEtchedBorder(EtchedBorder.LOWERED));
        }
        
        objectPanel.add (relVal);//, BorderLayout.CENTER);
        objectPanel.add (new JLabel ("<html><br></br></html>"));
        objectPanel.add (objDescriptScroller);//, BorderLayout.PAGE_END);
    }
    
    private void initElems ()
    {
        rowLabel = elemLabel (matrix.getElementInLine (row));
        colLabel = elemLabel (matrix.getElementInColumn(col));
    }
    
    private JLabel elemLabel (MatrixElement element)
    {
        String rowStr = "<html><br><span style=\"font-size:150%\">";
        rowStr += element.getName();
        rowStr += "<span style=\"font-size:100%\"><br>";
        if (element.getResponsible() != null)
        rowStr += element.getResponsible().getInitials();
        else
        rowStr += Conf.getConf().getEntry("NoResponsibleError");
        rowStr += "</html>";
        
        JLabel retLabel = new JLabel (rowStr, JLabel.LEFT);
        return retLabel;
    }
    
    protected MatrixEntry getEntry ()
    {
        return ((MatrixEntry) object);
    }
    
    public void update ()
    {
        gui.setEntryPanel (row, col);
    }
    public void edit()
    {
        new RelationEditor (getEntry(), this, matrix.getElementInColumn (col), matrix.getElementInLine (row), dsm);
    }
    
    public class EntryButtonBar extends ButtonBar
    {
        public EntryButtonBar (EntryPanel ePanel)
        {
            super(ePanel);
        }
        
        protected void initButtons ()
        {
            edit = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("EditIcon"), "Beziehung bearbeiten", true);
            edit.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("EditIconClicked"));
        }
    }

}
