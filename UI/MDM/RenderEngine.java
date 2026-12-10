package UI.MDM;

import Datastructure.*;
import Util.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import javax.swing.border.*;
import java.awt.geom.*;
import javax.swing.text.*;

import java.util.*;
/**
 * Write a description of class RenderEngine here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
public class RenderEngine extends JPanel
{
    private ProjectManager pManager;
    private MDMGUI gui;

    private JPanel matrixPanel;
    private JButton[][] matrixButtons;
    private JScrollPane scrollPane;

    public RenderEngine (ProjectManager pManager, MDMGUI gui)
    {
        super();

        this.pManager = pManager;
        this.gui = gui;

        this.setLayout (new BorderLayout());

        initMatrixPanel();
        //this.add (scrollPane, BorderLayout.CENTER);

        //setZoomSlider();

        this.setPreferredSize (new Dimension (800, 800));
        /**
         * Hier steht, ob die Tabelle immer gescrollt oder immer geschrumpft wird!!!!
         */
        //table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        this.setVisible(true);
    }

    public void initMatrixPanel()
    {
        if (matrixPanel != null) remove (matrixPanel);
        matrixPanel = new JPanel();

        matrixPanel.setLayout (new GridLayout (2, 2));

        /*matrixPanel.add (new JButton ("Hallo"));
        matrixPanel.add (new JButton ("Welt"));
        matrixPanel.add (new JButton ("Hello"));
        matrixPanel.add (new JButton ("World"));*/

        matrixPanel.setLayout (new GridLayout (Math.max(pManager.getDomainCount(), 1), pManager.getDomainCount()));

        matrixButtons = new JButton[pManager.getDomainCount()][pManager.getDomainCount()];

        for (int i = 0; i < pManager.getDomainCount(); ++i)
        {
            for (int j = 0; j < pManager.getDomainCount(); ++j)
            {
                if (i == j)
                {
                    matrixButtons[i][j] = new JButton ("DSM:  " + pManager.getName(i, j));
                }
                else if (j > i)
                {
                    matrixButtons[i][j] = new JButton ("DMM:  " + pManager.getName(i, i) + "  -  " + pManager.getName (j, j));
                }
                else
                {
                    matrixButtons[i][j] = new JButton ();
                    matrixButtons[i][j].setEnabled(false);
                }
                if (j >= i)
                {
                    matrixButtons[i][j].addActionListener (new MatrixActionListener (i, j, pManager));
                }
                matrixPanel.add (matrixButtons[i][j]);
            }
        }

        matrixPanel.setPreferredSize(new Dimension (800, 800));

        //scrollPane = new JScrollPane (matrixPanel);
        //add (scrollPane, BorderLayout.CENTER);
        add (matrixPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    public static class MatrixActionListener implements ActionListener
    {
        private int i, j;
        private ProjectManager pManager;

        public MatrixActionListener (int i, int j, ProjectManager pManager)
        {
            this.i = i;
            this.j = j;
            this.pManager = pManager;
        }

        public void actionPerformed (ActionEvent e)
        {
            pManager.editMatrix(i, j);
        }
    }
}
