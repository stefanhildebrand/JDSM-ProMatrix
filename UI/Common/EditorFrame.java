package UI.Common;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.*;

import Datastructure.*;
import Util.*;

/**
 * Beschreiben Sie hier die Klasse EditorFrame.
 * 
 * @author Stefan Hildebrand
 * @version seit .4.6.5
 */
public class EditorFrame extends JFrame
{
    private EditorPanel editorPane;
    
    public EditorFrame (EditorPanel editorPane, String windowTitle)
    {
        super (windowTitle);
        
        this.editorPane = editorPane;
        
        this.setLayout (new BorderLayout());
        add (new JScrollPane(editorPane), BorderLayout.CENTER);
        
        JIconButton okButton = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("FinishedIcon"), "Fertig", false);
        okButton.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("FinishedIconClicked"));
        okButton.setBorderPainted(true);
        okButton.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    finish();
                }
            });
        this.getRootPane().setDefaultButton(okButton);

        JIconButton cancelButton = new JIconButton (Util.iconPath() + Conf.getConf().getEntry("CancelIcon"), "Abbrechen", false);
        cancelButton.setPressedIcon (Util.iconPath() + Conf.getConf().getEntry ("CancelIconClicked"));
        cancelButton.setBorderPainted(true);
        cancelButton.addActionListener (new ActionListener ()
            {
                public void actionPerformed (ActionEvent e)
                {
                    cancel();
                }
            });
        
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout (new BorderLayout());
        buttonPanel.add (okButton, BorderLayout.LINE_START);
        buttonPanel.add (cancelButton, BorderLayout.LINE_END);

        JPanel buttonBand = new JPanel();
        buttonBand.setLayout (new BorderLayout());
        buttonBand.add (buttonPanel, BorderLayout.LINE_END); 
        
        add (buttonBand, BorderLayout.PAGE_END);
        
        pack();
        setVisible(true);
    }
    
    private void cancel()
    {
        setVisible (false);
    }
    
    private void finish()
    {
        editorPane.finish();
        setVisible (false);
    }
}
