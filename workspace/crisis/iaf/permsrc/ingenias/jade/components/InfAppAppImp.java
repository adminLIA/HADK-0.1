

/**
 *
 *
 *  Description of the task /
 *
 * 
 *@author     Jorge J. Gomez
 *@version    1.0
 */

package ingenias.jade.components;

import java.awt.*;
import java.util.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import ingenias.jade.exception.*;
import ingenias.jade.mental.CanHelpE;
import ingenias.jade.mental.NeedHelpE;
import ingenias.jade.mental.NoneE;
import ingenias.jade.mental.UpdateE;



public  class InfAppAppImp extends InfAppApp{
	
	public static int WIDTH = 300;
	public static int HEIGHT = 300;
	
	
	JFrame userGUI=new JFrame();
	DefaultTableModel dangerModel = new DefaultTableModel(UserAppAppImp.LIM_X, UserAppAppImp.LIM_Y);
	JTable dangerTable = new JTable(dangerModel);

	
	
	public InfAppAppImp(){
		super();
	}
	
	

 	public void showGUI(){
		
 		// Create Frame and Add City Map Image as background: one of img/maps, at random
		String[] map = chooseMap();
		final ImageIcon icon = new ImageIcon(map[0]);
		System.out.println("[map] the information window shows " + map[1] + " (" + map[0] + ")");
		 
		userGUI.getContentPane().setLayout(new BorderLayout());
		JPanel panel = new JPanel(new BorderLayout())
		{
			protected void paintComponent(Graphics g)
			{
				//  Scale image to size of component (ivan)
				Dimension d = getSize();
				g.drawImage(icon.getImage(), 0, 0, d.width, InfAppAppImp.HEIGHT, null);
 				
				//  Dispaly image at at full size
//				g.drawImage(icon.getImage(), 0, 0, null);
 
				//  Scale image to size of component
//				Dimension d = getSize();
//				g.drawImage(icon.getImage(), 0, 0, d.width, d.height, null);
 
				//  Fix the image position in the scroll pane
//				Point p = scrollPane.getViewport().getViewPosition();
//				g.drawImage(icon.getImage(), p.x, p.y, null);

				// For the table (COLLAPSE the GUI. Do not use )
				//int rowHeight= d.width / UserAppAppImp.LIM_Y;
				//dangerTable.setRowHeight(rowHeight);
				
				
				super.paintComponent(g);
			}
		};
		panel.setOpaque( false );
		userGUI.getContentPane().add( panel );
		
		
		
		
 		
		// Initialise
 		Dimension dim=java.awt.Toolkit.getDefaultToolkit().getScreenSize();
		userGUI.setLocation(dim.width/2,dim.height/2);
		userGUI.setTitle("Information GUI - "+map[1]+" - "+getOwner().getName());
		
				
		
		// Initialise dangerModel
		initDangerModel();
		
		// add the table
		DangerCellRenderer renderer = new DangerCellRenderer();
		dangerTable.setDefaultRenderer(Object.class, renderer);
		dangerTable.setOpaque(false);
		dangerTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		int rowHeight= this.HEIGHT / UserAppAppImp.LIM_Y;
		dangerTable.setRowHeight(rowHeight);
		panel.add(dangerTable);
		
		
	   
				
		// Pack the GUI
		// the map and the grid take the whole window, without the title bar
		userGUI.getContentPane().setPreferredSize(new Dimension(this.WIDTH,this.HEIGHT));
		userGUI.pack();
		userGUI.doLayout();
		// the map in the foreground: in front of the windows of the users, and always visible
		userGUI.setAlwaysOnTop(true);
		userGUI.setVisible(true);
		userGUI.toFront();

	}

	/** The names of the cities of the maps of img/maps (otherwise, the name of the file). */
	private static final Map<String, String> CITIES = Map.of(
		"vigo", "Vigo", "ourense", "Ourense", "santiago", "Santiago de Compostela", "coruna", "A Coru\u00f1a");

	/**
	 * The map of the city, chosen at random among the images of img/maps (img/city.jpg
	 * if there is none): {file, name of the city}. The JaCaMo version does the same.
	 */
	static String[] chooseMap() {
		java.io.File[] maps = new java.io.File("img/maps").listFiles(
			f -> f.getName().toLowerCase().matches(".*\\.(jpg|jpeg|png|gif)"));
		if (maps == null || maps.length == 0)
			return new String[] {"img/city.jpg", "the city"};
		Arrays.sort(maps);
		java.io.File chosen = maps[new Random().nextInt(maps.length)];
		String key = chosen.getName().replaceFirst("\\.[^.]*$", "");
		return new String[] {chosen.getPath(), CITIES.getOrDefault(key.toLowerCase(), key)};
	}

public void showDanger(boolean[][] danger){

	int limX = UserAppAppImp.LIM_X;
    int limY = UserAppAppImp.LIM_Y;      
    for (int x=0; x<limX; x++){
  	  for(int y=0; y<limY; y++){
  		  boolean b =danger[x][y];
  		  dangerModel.setValueAt(Boolean.valueOf(b), x, y);
  	  }
    }

} 
/** Marks one dangerous location (the AgentSpeak version uses it; this one shows the whole matrix). */
public void showDangerAt(int x, int y){
	dangerModel.setValueAt(Boolean.TRUE, x, y);
}

private void initDangerModel(){
	int limX = UserAppAppImp.LIM_X;
    int limY = UserAppAppImp.LIM_Y;      
    for (int x=0; x<limX; x++){
  	  for(int y=0; y<limY; y++){
  		  dangerModel.setValueAt(Boolean.FALSE, x, y);
  	  }
    }	
}
 
}

 