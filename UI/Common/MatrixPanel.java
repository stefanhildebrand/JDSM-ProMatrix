package UI.Common;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.*;

import Datastructure.*;
import Util.*;



/**
 * Beschreiben Sie hier die Klasse MatrixPanel.
 * 
 * @author (Ihr Name) 
 * @version (eine Versionsnummer oder ein Datum)
 */
public class MatrixPanel extends JPanel
{
    protected GUIInterface gui;
    protected Matrix matrix;
    
    protected MatrixData miscData;
    
    protected MatrixButtonBar mButtonBar;
    protected JScrollPane buttonScroller;
    
    protected JPanel dataPanel;
        protected JLabel nameLabel;
        protected JLabel typeLabel;
        protected JLabel elementTypeLabel;
        protected JLabel algoTypeLabel;
    
    public MatrixPanel (GUIInterface gui, Matrix matrix, MatrixData miscData)
    {
        this.gui = gui;
        this.matrix = matrix;

        this.miscData = miscData;
        
        initPanel();
        
        
        this.setPreferredSize(new Dimension (280, 200));
    }
        
    protected void initPanel()
    {
        this.setLayout(new BoxLayout (this, BoxLayout.PAGE_AXIS));
        
        mButtonBar = new MatrixButtonBar (this);
        buttonScroller = new JScrollPane (mButtonBar);
        buttonScroller.setPreferredSize(new Dimension(Conf.getConf().getIntEntry("IconPanelWidth"),Conf.getConf().getIntEntry("IconPanelHeight")));
        add (buttonScroller);//, BorderLayout.PAGE_START);
        buttonScroller.setAlignmentX (Component.CENTER_ALIGNMENT);
        buttonScroller.setBorder (BorderFactory.createEmptyBorder());
        
        dataPanel = new JPanel();
        dataPanel.setLayout(new BoxLayout (dataPanel, BoxLayout.PAGE_AXIS));//(new GridLayout (0, 1));
    
        String name = miscData.getName();
        String type = miscData.getType().toString();
        String elementType = miscData.getElementType().toString();
        String algoType = miscData.getAlgoType().toString();
        
        nameLabel = new JLabel ("<html><h1>" + name + "</h1></html>", JLabel.LEFT);
        typeLabel = new JLabel ("<html><h4>vom Typ </h4><h2>" + type + "</h2></html>", JLabel.LEFT);
        elementTypeLabel = new JLabel ("<html><h4> mit Elementen vom Typ </h4><h2>" + elementType + "</h2></html>", JLabel.LEFT);
        if (miscData.getAlgoType() == MatrixData.algorithmTypes.clustered)
        {
            algoTypeLabel = new JLabel ("<html><h4>im Zustand  </h4><h2>" + algoType + "</h2><br><h4>mit den Parametern </h4><br><h3> powc	c = " + miscData.getPowec() + "<br> powdep = " + miscData.getPowdep() + "<br> powbid = " + miscData.getPowbid() + "</h3></html>", JLabel.LEFT);
        }
        else
        {
            algoTypeLabel = new JLabel ("<html><h4> im Zustand  </h4><h2>" + algoType + "</h2></html>", JLabel.LEFT);
        }        

        dataPanel.add (nameLabel);
        dataPanel.add (typeLabel);
        dataPanel.add (elementTypeLabel);
        dataPanel.add (algoTypeLabel);
        dataPanel.add (Box.createVerticalGlue());

        this.add (new JSeparator (SwingConstants.HORIZONTAL));
        this.add (dataPanel);
        this.add (Box.createVerticalGlue());
    }
    
    public void edit()
    {
        
    }
    
    public class MatrixButtonBar extends JPanel
    {
        protected MatrixPanel mPanel;
        protected JIconButton edit;
                
        public MatrixButtonBar (MatrixPanel mPanel)
        {
            super();
            this.mPanel = mPanel;
            
            this.setLayout(new BoxLayout (this, BoxLayout.LINE_AXIS));
            
            this.setBorder (BorderFactory.createEmptyBorder());
            
            initButtons();
            addActionListeners();
            addButtons();
        }
        
        protected void initButtons ()
        {
            edit = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("EditIcon"), "Matrix bearbeiten", true);
            edit.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("EditIconClicked"));
        }
        
        private void addActionListeners ()
        {
            edit.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    edit();
                }
            });
        }
        
        private void addButtons()
        {
            add (edit);
        }
    }
}