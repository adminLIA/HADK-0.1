/*
 *  Copyright (C) 2002 Jorge Gomez Sanz
 *  Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
 *  This file is part of INGENIAS IDE, a support tool for the INGENIAS
 *  methodology, availabe at http://grasia.fdi.ucm.es/ingenias or
 *  http://ingenias.sourceforge.net
 *  INGENIAS IDE is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2 of the License, or
 *  (at your option) any later version.
 *  INGENIAS IDE is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *  You should have received a copy of the GNU General Public License
 *  along with INGENIAS IDE; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */
package ingenias.module;

import ingenias.editor.ProjectProperty;
import ingenias.exception.NullEntity;
import ingenias.generator.browser.*;
import java.util.*;

/**
 *  This class generates stats of usage of items of your diagrams
 *
 *@author     Jorge Gomez
 *@created    14 of December of 2003
 */
public class ExampleReportGenerator extends ingenias.editor.extension.BasicToolImp {
	
	/**
	 *  Initialises the class with a file contianing a INGENIAS specification
	 *
	 *@param  file           Path to file containing INGENIAS specification
	 *@exception  Exception  Error accessing any file or malformed XML exception
	 */
	
	public ExampleReportGenerator(String file) throws Exception {
		super(file);
	}
	
	/**
	 *  Initialises the class giving access to diagrams in run-time
	 **/
	
	public ExampleReportGenerator(Browser browser) throws Exception {
		super(browser);
	}
	
	
	
	/**
	 *  Gets the description of this module
	 *
	 *@return    The description
	 */
	public String getDescription() {
		return "This module generates an stats report using the standard output. " +
		"The report indicates how many times each entity and relationship type " +
		"is used in the whole specification and in each diagram";
	}
	
	
	/**
	 *  Gets the name of this module
	 *
	 *@return    The name
	 */
	public String getName() {
		return "Example stats report";
	}
	
	
	/**
	 *  It creates stats of usage by traversing diagrams of your specification.
	 *  Resulting report appears in standard output or in the IDE
	 */
	public void run() {
		try {
			ingenias.editor.Log.getInstance().log(this.generateReport().toString());
		}
		catch (Exception ex) {
			ex.printStackTrace();
		}
	}
	
	
	/**
	 *  This module defines no properties
	 *
	 *@return    Empty properties
	 */
	public Vector<ProjectProperty> defaultProperties() {
		Vector<ProjectProperty> result=new Vector<ProjectProperty>();
		
		return result;
	}
	
	
	/**
	 *  Generates the report: the uses of each entity and relationship type in
	 *  the whole specification, followed by the same count for each diagram
	 *
	 *@return                A stringbuffer with the report
	 *@exception  Exception  Sth. went wrong
	 */
	private StringBuffer generateReport() throws Exception {
		Graph[] gs = browser.getGraphs().clone();
		Arrays.sort(gs, Comparator.comparing(Graph::getName, String.CASE_INSENSITIVE_ORDER));
		
		Map<String, Integer> stats = new TreeMap<String, Integer>();
		for (Graph g : gs) {
			count(stats, g.getRelationships());
			count(stats, entities(g));
		}
		StringBuffer report = new StringBuffer();
		report.append("Statistics of usage of meta-model entities and relationships\n");
		report.append(pad("Name", 40) + "Number of times it appears\n");
		report.append(pad("----", 40) + "--------------------------\n");
		append(report, stats, "");
		
		report.append("\nStatistics per diagram\n");
		report.append("----------------------\n");
		for (Graph g : gs) {
			Map<String, Integer> entityStats = new TreeMap<String, Integer>();
			Map<String, Integer> relationshipStats = new TreeMap<String, Integer>();
			int nentities = count(entityStats, entities(g));
			int nrelationships = count(relationshipStats, g.getRelationships());
			report.append("\nDiagram " + g.getName() + " (" + g.getType() + ")\n");
			report.append("  Entities: " + nentities + "\n");
			append(report, entityStats, "    ");
			report.append("  Relationships: " + nrelationships + "\n");
			append(report, relationshipStats, "    ");
		}
		return report;
	}
	
	
	/**
	 *  Entities of a diagram (each one once), or none if it cannot be read
	 */
	private GraphEntity[] entities(Graph g) {
		try {
			return g.getEntities();
		} catch (NullEntity e) {
			e.printStackTrace();
			return new GraphEntity[0];
		}
	}
	
	
	/**
	 *  Adds one use of the type of each element to stats
	 *
	 *@return    the number of elements
	 */
	private int count(Map<String, Integer> stats, Object[] elements) {
		for (Object element : elements) {
			String type = element instanceof GraphEntity ? ((GraphEntity) element).getType()
			                                             : ((GraphRelationship) element).getType();
			stats.merge(type, 1, Integer::sum);
		}
		return elements.length;
	}
	
	
	/**
	 *  Appends one "type :count" line per entry, with the given indentation
	 */
	private void append(StringBuffer report, Map<String, Integer> stats, String indent) {
		for (Map.Entry<String, Integer> e : stats.entrySet())
			report.append(indent + pad(e.getKey(), 40 - indent.length()) + ":" + e.getValue() + "\n");
	}
	
	
	private static String pad(String text, int width) {
		StringBuilder sb = new StringBuilder(text);
		while (sb.length() < width)
			sb.append(' ');
		return sb.toString();
	}
	
}
