

/*
    Copyright (C) 2005 Jorge Gomez Sanz
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    This file is part of INGENIAS Agent Framework, an agent infrastructure linked
    to the DTA Development Kit, and availabe at http://grasia.fdi.ucm.es/ingenias or
    http://ingenias.sourceforge.net. 

    INGENIAS Agent Framework is free software; you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation; either version 2 of the License, or
    (at your option) any later version.

    INGENIAS Agent Framework is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with INGENIAS Agent Framework; if not, write to the Free Software
    Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA

*/


package ingenias.tests;


import ingenias.testing.BasicMASTest;
import static org.junit.Assert.*;

import java.util.Vector;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;

import jade.core.*;
import jade.wrapper.StaleProxyException;
import jade.wrapper.State;
import ingenias.editor.entities.MentalEntity;
import ingenias.exception.TimeOut;
import ingenias.jade.MentalStateManager;
import ingenias.jade.MentalStateProcessor;
import ingenias.jade.graphics.MainInteractionManager;
import ingenias.jade.mental.*;
import ingenias.testing.*;
import ingenias.jade.IAFProperties;


public class OnlyOneComesTest extends BasicMASTest {
@Test
  public void testDemo(){			
	try {		
		// Access to the MSMs y MSPs		
		MentalStateManager msm0 = MSMRepository.getInstance().waitFor("CoordT0A_0");
		MentalStateProcessor msp0 = MSPRepository.getInstance().waitFor("CoordT0A_0");		
		MentalStateManager msm1 = MSMRepository.getInstance().waitFor("CoordT1A_0");
		MentalStateProcessor msp1 = MSPRepository.getInstance().waitFor("CoordT1A_0");
		MentalStateManager msm2 = MSMRepository.getInstance().waitFor("CoordT2A_0");
		MentalStateProcessor msp2 = MSPRepository.getInstance().waitFor("CoordT2A_0");
		//MentalStateManager msm3 = MSMRepository.getInstance().waitFor("CoordT3A_0");
		//MentalStateProcessor msp3 = MSPRepository.getInstance().waitFor("CoordT3A_0");
		MentalStateManager msmInf = MSMRepository.getInstance().waitFor("InfA_0");
		MentalStateProcessor mspInf = MSPRepository.getInstance().waitFor("InfA_0");
		// Wait to Initialisation
		TestUtils.waitForAgentInitialised(msp0);
		TestUtils.waitForAgentInitialised(msp1);
		TestUtils.waitForAgentInitialised(msp2);
		//TestUtils.waitForAgentInitialised(msp3);
		TestUtils.waitForAgentInitialised(mspInf);
		
		//////////////////////////// Asserts before Execution /////////////////////
		StateFF stateFF;
		String state, correctState;
		int x,y,cx,cy;
		Vector<MentalEntity> S, Safter;
		String agentName;
		
		agentName="CoordT0A_0";
		correctState="NONE";
		cx=0;
		cy=3;
		S = msm0.getMentalEntityByType("StateFF");
		assertTrue("StateFF should be initialised in the "+agentName+" agent.", S.size()==1);
		if(S.size()==1){
			stateFF = (StateFF) S.firstElement();
			state =stateFF.getState();
			x=stateFF.getSX();
			y=stateFF.getSY();
			assertTrue("The "+agentName+" state should be initialised with "+correctState,
				state.equals(correctState));
			assertTrue("The "+agentName+" state should be initialised with location ("+
					cx+","+cy+").",
					x==cx && y==cy);			
		}
		
		agentName="CoordT1A_0";
		correctState="CAN_HELP";
		cx=1;
		cy=3;
		S = msm1.getMentalEntityByType("StateFF");
		assertTrue("StateFF should be initialised in the "+agentName+" agent.", S.size()==1);
		if(S.size()==1){
			stateFF = (StateFF) S.firstElement();
			state =stateFF.getState();
			x=stateFF.getSX();
			y=stateFF.getSY();
			assertTrue("The "+agentName+" state should be initialised with "+correctState,
				state.equals(correctState));
			assertTrue("The "+agentName+" state should be initialised with location ("+
					cx+","+cy+").",
					x==cx && y==cy);			
		}
		agentName="CoordT2A_1";
		correctState="CAN_HELP";
		cx=0;
		cy=2;
		S = msm2.getMentalEntityByType("StateFF");
		assertTrue("StateFF should be initialised in the "+agentName+" agent.", S.size()==1);
		if(S.size()==1){
			stateFF = (StateFF) S.firstElement();
			state =stateFF.getState();
			x=stateFF.getSX();
			y=stateFF.getSY();
			assertTrue("The "+agentName+" state should be initialised with "+correctState,
				state.equals(correctState));
			assertTrue("The "+agentName+" state should be initialised with location ("+
					cx+","+cy+").",
					x==cx && y==cy);			
		}
		/*
		agentName="CoordT3A_1";
		correctState="CAN_HELP";
		cx=8;
		cy=9;
		S = msm3.getMentalEntityByType("StateFF");
		assertTrue("StateFF should be initialised in the "+agentName+" agent.", S.size()==1);
		if(S.size()==1){
			stateFF = (StateFF) S.firstElement();
			state =stateFF.getState();
			x=stateFF.getSX();
			y=stateFF.getSY();
			assertTrue("The "+agentName+" state should be initialised with "+correctState,
				state.equals(correctState));
			assertTrue("The "+agentName+" state should be initialised with location ("+
					cx+","+cy+").",
					x==cx && y==cy);			
		}
		*/
		// Execution
		MainInteractionManager.goAutomatic(); // tells the agents to start working
		
		// Seconds of the test.
		int seconds = 12;
		// Ask the user to press the Need Button
		System.out.println("THE FOLLOWING INSTRUCTIONS ARE NECESSARY TO PASS THIS TEST.");
		System.out.println("PLEASE, ON CoordT0A_0 agent at position (0,3), PRESS the "+
				"'Need Help' button.");
		System.out.println("The test will be finished in "+seconds+" seconds.");
		
		// Wait for a while		
		TestUtils.doNothing(seconds * 1000); // waits for some seconds
		
		
		////////////// Asserts after Execution /////////////////////////////
		agentName="CoordT0A_0";
		correctState="BEING_HELPED";
		Safter = msm0.getMentalEntityByType("StateFF");
		assertTrue("The "+agentName+" agent should have a state (StateFF)", Safter.size()==1);
		if(Safter.size()==1){
			StateFF stateFFAfter = (StateFF) Safter.firstElement();
			String stateAfter = stateFFAfter.getState();
			assertTrue("The "+agentName+" should be in "+correctState+" state. "+
					"It asked for help and there is another agent who can help it. "+
					"However its state is "+stateAfter+". "+
					"Please, make sure you pressed the right button. ",
					stateAfter.equals(correctState));
		}
		
		// One and only one doctor must be helping the affected agent
		String doctorState1, doctorState2;
		doctorState1="";
		doctorState2="";		
		agentName="CoordT1A_0";
		Safter = msm1.getMentalEntityByType("StateFF");
		assertTrue("The CoordT1A_0 agent should have a state (StateFF)", Safter.size()==1);
		if(Safter.size()==1){
			StateFF stateFFAfter = (StateFF) Safter.firstElement();
			doctorState1 = stateFFAfter.getState();
		}
		agentName="CoordT2A_0";
		Safter = msm2.getMentalEntityByType("StateFF");
		assertTrue("The "+agentName+" agent should have a state (StateFF)", Safter.size()==1);
		if(Safter.size()==1){
			StateFF stateFFAfter = (StateFF) Safter.firstElement();
			doctorState2 = stateFFAfter.getState();
		}
		assertTrue("One doctor should be helping the infected agent. No doctor is helping."+
				"The doctor states are "+doctorState1+" and "+doctorState2+".",
				doctorState1.equals("HELPING")||doctorState2.equals("HELPING"));
		
		assertTrue("Only one doctor must be helping the infected agent. One of the two doctors"+
				" should be still available (with CAN_HELP state)"+
				"The doctor states are "+doctorState1+" and "+doctorState2+".",
				doctorState1.equals("CAN_HELP")||doctorState2.equals("CAN_HELP"));
		
		
		/*
		agentName="CoordT3A_0";
		correctState="CAN_HELP";
		Safter = msm3.getMentalEntityByType("StateFF");
		assertTrue("The "+agentName+" agent should have a state (StateFF)", Safter.size()==1);
		if(Safter.size()==1){
			StateFF stateFFAfter = (StateFF) Safter.firstElement();
			String stateAfter = stateFFAfter.getState();
			assertTrue("The "+agentName+" should be in "+correctState+" state. "+
					"It cannot help the requester because of being too far from the requester. "+
					"However its state is "+stateAfter+". "+
					"Please, make sure you pressed the right button.",
					stateAfter.equals(correctState));
		}*/
		agentName="InfA_0";
		Safter = msmInf.getMentalEntityByType("IStateFF");
		assertTrue("The "+agentName+" agent should have a state (IStateFF).", Safter.size()==1);
		if(Safter.size()==1){
			IStateFF stateFFAfter = (IStateFF) Safter.firstElement();
			boolean[][] danger = stateFFAfter.getDanger();
			assertTrue("The city map is not initialised properly. The location(0,0) "+
					"is not initialised to false.",
					!danger[0][0]);
			assertTrue("The city map is not updated at the affected location(0,3)",
					danger[0][3]);			
		}
		
	} catch (TimeOut e) {
		// TODO Auto-generated catch block
		System.out.println("Time out accessing to MSMs and MSPs.");
		e.printStackTrace();
	}
  }
}

 