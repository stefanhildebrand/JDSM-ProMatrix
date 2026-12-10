package UI.Common;

 import UI.DSM.*;
 import UI.DMM.*;
 
 import Util.*;
 
 import javax.swing.ImageIcon;
 import javax.swing.JFrame;
 import javax.swing.JLabel;
 import javax.swing.*;
 import java.awt.Toolkit;
 import java.awt.event.*;
 import java.awt.*;


public class StarterGraf extends JFrame
{
    public StarterGraf ()
    {
        super("Bild anzeigen");
        this.setIconImage(new ImageIcon(Util.iconPath() + Conf.getConf().getEntry ("Icon")).getImage());
        this.setUndecorated (true);
        this.getRootPane().setWindowDecorationStyle (JRootPane.NONE);
        Dimension frameSize = new Dimension (500, 500);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int top = (screenSize.height - frameSize.height) /2;
        int left = (screenSize.width - frameSize.width) /2;
        this.setSize(frameSize);
        this.setLocation (left, top);
        this.setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        ImageIcon startPic = new ImageIcon(Util.iconPath() + Conf.getConf().getEntry ("Startbild"));
        startPic = new ImageIcon(startPic.getImage().getScaledInstance((int) frameSize.getWidth(), (int) frameSize.getHeight(), Image.SCALE_SMOOTH));
        
        this.setLayout (new BorderLayout());
        add(new JLabel(startPic), BorderLayout.CENTER);
        
        JButton newDSM = new JButton ("Neue DSM");
        newDSM.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                new DSMGUI();
                setVisible(false);
            }
        });
        /*JButton newDMM = new JButton ("Neue DMM");
        newDMM.addActionListener (new ActionListener ()
        {
            public void actionPerformed (ActionEvent e)
            {
                new DMMGUI();
                setVisible(false);
            }
        });*/
        
        JPanel ButtonPanel = new JPanel();
        ButtonPanel.setLayout (new GridLayout (1, 0));
        ButtonPanel.add (newDSM);
        //ButtonPanel.add (newDMM);

        
        JPanel superButtonPanel = new JPanel();
        superButtonPanel.setLayout (new BorderLayout());
        
        superButtonPanel.add (ButtonPanel, BorderLayout.CENTER);

        pack();
        setVisible(true);
        this.setAlwaysOnTop(true);
    }
}
