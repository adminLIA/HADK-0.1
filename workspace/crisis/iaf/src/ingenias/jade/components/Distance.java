package ingenias.jade.components;

public class Distance{
	public static double DIST_MAX=7.0;
	/** Calculates whether the distance between two points is less or
	 * equal to a distance. 
	 * @param x1 X coordinate of first point.
	 * @param y1 Y coordinate of first point.
	 * @param x2 X coordinate of first point.
	 * @param y2 Y coordinate of first point.
	 * @param dist coordinate of first point.	 
	 */
	public static boolean closeEnough(int x1, int y1, int x2, int y2,
			double distMax){
		int distX=Math.abs(x2-x1);
		int distY=Math.abs(y2-y1);
		double dist=Math.sqrt(distX*distX + distY*distY);
		return (dist<=distMax);		
	}

}
