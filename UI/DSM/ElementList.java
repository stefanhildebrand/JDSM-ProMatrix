package UI.DSM;

import Datastructure.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Beschreiben Sie hier die Klasse ElementList.
 * 
 * @author Stefan Hildebrand 
 * @version ab 0.4.4
 */
public class ElementList extends JFrame
{
    private MatrixElement[] elements;
    private JLabel[] elementFields;
    private JPanel scrollPanel; 
    private JScrollPane  scroller;
    private JButton Close;
    
    private JMenuBar Menue;
    JMenu file;
    JMenu Help;
    
    JMenuItem SaveList;
    JMenuItem Finish;
    JMenuItem Documentation;
    JMenuItem Info;
    
    DSM dsm;
    
    public ElementList (DSM dsm)
    {
        super ("Übersicht über Elemente");
        
        this.dsm = dsm;
        this.elements = dsm.getElements();
        
        scrollPanel = new JPanel();
        scrollPanel.setLayout (new GridLayout (0, 1));
        
        elementFields = new JLabel[elements.length];
        for (int i = 0; i < elements.length; ++i)
        {
            elementFields[i] = new JLabel (/*"<html><h4>" +*/ elements[i].toString() /*+ "</h4></html>"*/);
            elementFields[i].setPreferredSize(new Dimension (200, 25));
            elementFields[i].setSize(new Dimension (200, 25));
            elementFields[i].setMaximumSize(new Dimension (200, 25));
            scrollPanel.add (elementFields[i]);
        }
        
        scroller = new JScrollPane (scrollPanel);
        
        this.setLayout (new BorderLayout ());
        this.add (scroller, BorderLayout.CENTER);
        
        Close = new JButton ("OK");
        Close.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                setVisible (false);
            }
        });
        this.add (Close, BorderLayout.PAGE_END);
        
        initMenue();
        
        this.pack();
        this.setBounds (0, 0, 400, 400);
        this.setExtendedState (Frame.MAXIMIZED_VERT);
        this.setVisible(true);
    }
    
    private void initMenue ()
    {
        Menue = new JMenuBar ();
        file = new JMenu ("Datei");
        Help = new JMenu ("Hilfe");

        Finish = new JMenuItem ("Schließen");
        Documentation = new JMenuItem ("Hilfe");
        Info = new JMenuItem ("Info");
        
        Menue.add (file);
        Menue.add (Help);

        file.add (Finish);
        
        Help.add (Documentation);
        Help.add (Info);
        
        Finish.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                setVisible (false);
            }
        });

        
        this.setJMenuBar (Menue);
    }

}
