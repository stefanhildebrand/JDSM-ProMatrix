package Datastructure;

/**
 * Write a description of class Tripel here.
 * 
 * @author (your name) 
 * @version seit 0.5.10 Yasmin
 */
public class Tripel
{
    public int x;
    public int y;
    public int z;

    private String name;
    
    public Tripel (int x, int y, int z)
    {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
    public Tripel (int x, int y, int z, String name)
    {
        this (x, y, z);
        this.name = name;
    }
    
    public String getName ()
    {
        return this.name;
    }
    
    public void setName (String newName)
    {
        this.name = newName;
    }
}

