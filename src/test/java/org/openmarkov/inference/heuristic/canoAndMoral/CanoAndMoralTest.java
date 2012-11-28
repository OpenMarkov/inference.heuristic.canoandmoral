/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/
package org.openmarkov.inference.heuristic.canoAndMoral;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.openmarkov.core.action.PNEdit;
import org.openmarkov.core.action.PNUndoableEditEvent;
import org.openmarkov.core.action.RemoveNodeEdit;
import org.openmarkov.core.exception.NotEnoughMemoryException;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.io.probmodel.PGMXReader;

public class CanoAndMoralTest {

	private String testFile = "optifox-tuning_v006f(PG).pgmx";
	
	private ProbNet probNet = null;
	
	@Before
	/**  */
	public void setUp() throws Exception {
		URL url = this.getClass().getClassLoader().getResource(testFile);
		String fileNameWithPath = url.getFile();
		probNet = new PGMXReader().loadProbNet(fileNameWithPath).getProbNet();
	}
	
	@Test
	public final void testLoadProbNet() throws NotEnoughMemoryException {
		assertNotNull(probNet);

		// Variables to eliminate = all the variables
		List<Variable> variablesToEliminate = probNet.getChanceAndDecisionVariables();
		List<List<Variable>> setsOfVariablesToEliminate = new ArrayList<>(1);
		setsOfVariablesToEliminate.add(variablesToEliminate);
		CanoMoralElimination heuristic = new CanoMoralElimination(probNet, setsOfVariablesToEliminate);
		
		HashSet<Variable> eliminatedVariables = new HashSet<Variable>();
		
		// Ask the heuristic for the variables. All of them must be removed and only once.
		Variable variable;
		while ((variable = heuristic.getVariableToDelete()) != null) {
			assertFalse(eliminatedVariables.contains(variable));
			PNEdit edit = new RemoveNodeEdit(probNet, variable);
			PNUndoableEditEvent event = new PNUndoableEditEvent(this, edit, probNet);
			try {
				heuristic.undoableEditWillHappen(event);
			} catch (Exception e) {
				fail("Exception launched announcing event.");
			}
			try {
				heuristic.undoableEditHappened(event);
			} catch (Exception e) {
				fail("Exception launched removing variable.");
			}
		}
		assertEquals(variablesToEliminate.size(), variablesToEliminate.size());
		assertNull(variable);
	}

}
