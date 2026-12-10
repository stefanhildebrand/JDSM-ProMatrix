package UI.Common;

import javax.swing.*;
import java.awt.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import javax.swing.border.*;
import java.awt.geom.*;
import javax.swing.text.*;

import java.io.*;
import java.util.*;
/*Quelle: http://stackoverflow.com/questions/620929/rotate-a-swing-jlabel
 * Zugriff: 31.3.2015, 11:15 Uhr
 */
public class rotateLabel extends JLabel
{
    public rotateLabel (Direction direction)
    {
        this.direction = direction;
    }

    private Direction direction;
    private boolean needsRotate;

    @Override
    public Dimension getSize()
    {
        if (!needsRotate)
        {
            return super.getSize();
        }

        Dimension size = super.getSize();

        switch (direction)
        {
            case VERTICAL_DOWN:
            case VERTICAL_UP:
            return new Dimension (size.height, size.width);
            default:
            return super.getSize();
        }
    }

    @Override
    public int getHeight()
    {
        return getSize().height;
    }

    @Override
    public int getWidth ()
    {
        return getSize().width;
    }

    @Override
    protected void paintComponent (Graphics g)
    {
        Graphics2D gr = (Graphics2D) g.create();

        switch (direction)
        {
            case VERTICAL_UP:
            gr.translate (0, getSize().getHeight());
            gr.transform (AffineTransform.getQuadrantRotateInstance (-1));
            break;
            case VERTICAL_DOWN:
            gr.transform(AffineTransform.getQuadrantRotateInstance (1));
            gr.translate(0, -getSize().getWidth());
            break;
            default: 
        }

        needsRotate = true;
        super.paintComponent (gr);
        needsRotate = false;
    }
    
    public enum Direction 
    {
        HORIZONTAL, VERTICAL_UP, VERTICAL_DOWN;
    }
}
    
    