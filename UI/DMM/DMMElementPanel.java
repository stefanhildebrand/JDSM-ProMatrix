package UI.DMM;

import UI.Common.*;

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
public class DMMElementPanel extends ElementPanelInterface
{
    public DMMElementPanel (GUIInterface gui, DMM dmm, int row, int col, MatrixElement element)
    {
        super (gui, dmm, row, col, element);
                
        initPanel();
    }
        
    protected void initPanel()
    {
        bBar = new DMMElementButtonBar (this);
        super.initPanel(true);
        
        add (new JSeparator (SwingConstants.HORIZONTAL));
        
        this.add (objectPanel);
        objectPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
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
        super.initObj(true);
        if (((MatrixElement) object).getInterfaceDriver())
        {
            objectPanel.add (new JLabel ("<html><color=\"#" + Conf.getConf().getEntry("iDriverTextColor") + "\"><h3>" + Conf.getConf().getEntry("iDriver") + "</h3></html>"));
        }
        if (((MatrixElement) object).getCluster() != null)
        {
           objectPanel.add (new JLabel ("<html><h3>Cluster: " + ((MatrixElement) object).getCluster().getID() + "</h3></html>"));
        }
        super.initObjDescript();
        objectPanel.add (new JLabel ("<html><br></br></html>"));
        objectPanel.add (objDescriptScroller);//, BorderLayout.PAGE_END);
    }

    protected MatrixElement getElement ()
    {
        return ((MatrixElement) object);
    }
    
    public void update ()
    {
        gui.setElementPanel(row, col);
    } 
    public void edit()
    {
        ElementEditor elemEdit = new ElementEditor (getElement(), this, false);
        String windowTitle = "Element bearbeiten";
        new EditorFrame (elemEdit, windowTitle);
    }
    
    public class DMMElementButtonBar extends ButtonBar
    {
        public DMMElementButtonBar (DMMElementPanel ePanel)
        {
            super (ePanel);
        }
        
        protected void initButtons ()
        {
            edit = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("EditIcon"), "Element bearbeiten", true);
            edit.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("EditIconClicked"));
        }
    }

}