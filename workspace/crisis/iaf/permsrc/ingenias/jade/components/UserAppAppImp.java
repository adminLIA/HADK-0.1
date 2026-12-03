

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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;

import javax.swing.Box;
import javax.swing.*;

import ingenias.jade.exception.*;
import ingenias.jade.mental.*;



public  class UserAppAppImp extends UserAppApp{
	static final int LIM_X=10;
	static final int LIM_Y=10;	
	JFrame userGUI=new JFrame();
	JTextField xT = new JTextField();
	JTextField yT = new JTextField();	
	JButton updateB=new JButton("Update Location");	
	JButton needHelpB=new JButton("Need Help");
	JButton canHelpB=new JButton( "Can Help ");
	JButton noneB=new JButton(    "  None   ");
	JLabel msgL=new JLabel("");
	public static int xcolumn=0;
	public static int ycolumn=0;
	private static String syncstring="foo";

	public static Point getPoint(){
		Dimension dim=java.awt.Toolkit.getDefaultToolkit().getScreenSize();
		synchronized(syncstring){
			Point cpoint=new Point(xcolumn*(dim.width/5),ycolumn*(dim.height/3));
			if ((xcolumn+1)==5)
				ycolumn=(ycolumn+1)%3;
			xcolumn=(xcolumn+1)%5;
			return cpoint;
		}
	}

	public UserAppAppImp(){
		super();
	}	
	public void showGUI(){

		userGUI.setLocation(getPoint());
		userGUI.setTitle(getOwner().getName()+" - User GUI");
		Box box=javax.swing.Box.createVerticalBox();
		userGUI.getContentPane().add(box);
		box.add(new JLabel("agent: "+this.getOwner().getLocalName()));
		// Add Location Components
		Box boxLoc = Box.createHorizontalBox();
		boxLoc.setMaximumSize(new Dimension(300,20));
		boxLoc.add(new JLabel("Location. X:"));
		boxLoc.add(xT); 
		xT.setText("0");
		boxLoc.add(new JLabel("Y:"));
		boxLoc.add(yT);
		yT.setText("0");
		box.add(boxLoc);
		// Add Action Buttons
		box.add(updateB);
		box.add(needHelpB);
		box.add(canHelpB);
		box.add(noneB);

		// Add Message Label
		box.add(msgL);

		// Add the behaviour of buttons
		updateB.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent arg0) {
				if(validLocation()){
					UpdateE nevent= new UpdateE();
					nevent.setX(Integer.parseInt(xT.getText()));
					nevent.setY(Integer.parseInt(yT.getText()));				
					try {
						getOwner().getMSM().addMentalEntity(nevent);
					} catch (ingenias.exception.InvalidEntity ex){
						ex.printStackTrace();
					}				
				}
			}
		});
		needHelpB.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent arg0) {
				if(validLocation()){
					NeedHelpE nevent= new NeedHelpE();
					nevent.setX(Integer.parseInt(xT.getText()));
					nevent.setY(Integer.parseInt(yT.getText()));				
					try {
						getOwner().getMSM().addMentalEntity(nevent);
					} catch (ingenias.exception.InvalidEntity ex){
						ex.printStackTrace();
					}				
				}
			}
		});
		canHelpB.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent arg0) {
				if(validLocation()){
					CanHelpE nevent= new CanHelpE();
					nevent.setX(Integer.parseInt(xT.getText()));
					nevent.setY(Integer.parseInt(yT.getText()));				
					try {
						getOwner().getMSM().addMentalEntity(nevent);
					} catch (ingenias.exception.InvalidEntity ex){
						ex.printStackTrace();
					}				
				}
			}
		});
		noneB.addActionListener(new ActionListener(){
			public void actionPerformed(ActionEvent arg0) {
				if(validLocation()){
					NoneE nevent= new NoneE();
					nevent.setX(Integer.parseInt(xT.getText()));
					nevent.setY(Integer.parseInt(yT.getText()));				
					try {
						getOwner().getMSM().addMentalEntity(nevent);
					} catch (ingenias.exception.InvalidEntity ex){
						ex.printStackTrace();
					}				
				}
			}
		});

		// Pack the GUI
		userGUI.setSize(new Dimension(300,300));
		userGUI.doLayout();
		userGUI.setVisible(true);
	}

	public boolean validLocation(){
		int x = Integer.parseInt(xT.getText());
		int y = Integer.parseInt(yT.getText());
		if(0<=x && x<LIM_X && 0<=y && y<LIM_Y ){
			showMsg("");			
			return true;
		}else{
			showMsg("Not Valid Location");
			return false;
		}
	}

	public void showMsg(String str){
		msgL.setText(str);
	}

	public void showLocation(int x, int y){
		xT.setText(""+x);
		yT.setText(""+y);		
	}



}

