REQUIREMENTS

The system requires the following programs to be installed in your computer.
- JAVA 6 (JDK 1.6.0 ,JRE 1.6.0)  	(available at http://java.sun.com/)
- Apache Ant 1.6.5    		(available at http://ant.apache.org/)

You may need to recompile everthing to make it compatible with your current install. To do so, go to the IDK home and type "ant compile". This will trigger a full compilation of every piece of software.

HOW TO USE

1. Launch the system. You can use any of the following scripts:
- start-simple.bat   	(with four users)
- start-serious.bat	(with ten users)
Several windows will appear. There will be two types of windows, one with a map and the others representing the different coordinator agents. Each agent aids an individual user in the crisis scenario.

For the linux users:
$> sh start-simple.bat
$> sh start-serious.bat

2. Select the position of each user with the coordinator agent GUI. Change the position (in the interval 0..9 for x and y), and press 'Update Location' in those windows where the position was modified. This can be repeated whenever the user changes his position.

3. Those users with capability of aiding other users, should inform the coordinators. For instane, users with medical capabilities should inform the system of this. As an example, choose some of the coordinator windows and press the  'Can Help' button in some of the windows. No graphical change is noticed, however the corresponding users are considered as doctors from now on.

4. The poisonous-affected person asks for help. This is simulated by choosing one of the windows and pressing the button 'Need Help'. From now on, this window will be the one assigned to the poisoned person. The following events should occur.
- If there are any doctors (previous step) close enough, one of the doctors is asked to go to help to the location of the affected user, with the message 'Go to (-,-) for helping CoordA_* agent' 
- All the other users are alerted of the dangerous location, with the message 'Alert! Infection in (-,-). Avoid this location'.
- The poisonous-affected person receives any of the two following messages:
	- 'No local help is found'
	- 'CoordA_* is coming to help you'.
- The City Map is updated, the infected location changes its background color to red.

5. The doctor (person with medical capabilities) goes to help the affected person. You must change the location by writing down the position of the affected person and pressing 'Update Location' button on the doctor window. 

6. The doctor heals the affected person. Both the affected person and the doctor press the 'None' button to indicate they have changed their state. These state changes are the affected person is healed and the doctor has finished helping.

7. The doctor can offer his help againg by pressing the 'Can Help' button.


SOME ACLARATIONS

The Multi-agent System needs the users to report their acts and moving:
 - When the users change their location, they should indicate their new position to the Coordination Agent, through the corresponding Graphical User Interface(GUI). In this manner, the location is not changed until the user does not reach to the corresponding location and indicates so.
- The doctors are not considered so until they offer their help.
- The poisonous-affected person must ask for help by pressing the corresponding button.
