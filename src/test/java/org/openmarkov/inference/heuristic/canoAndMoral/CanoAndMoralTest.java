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

import org.junit.Test;
import org.openmarkov.core.action.PNEdit;
import org.openmarkov.core.action.PNUndoableEditEvent;
import org.openmarkov.core.action.RemoveNodeEdit;
import org.openmarkov.core.exception.NotEvaluableNetworkException;
import org.openmarkov.core.exception.ParserException;
import org.openmarkov.core.inference.InferenceAlgorithm;
import org.openmarkov.core.inference.InferenceAlgorithmBNTest;
import org.openmarkov.core.inference.heuristic.EliminationHeuristic;
import org.openmarkov.core.inference.heuristic.HeuristicFactory;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.inference.variableElimination.VariableElimination;
import org.openmarkov.io.probmodel.PGMXReader;

public class CanoAndMoralTest extends InferenceAlgorithmBNTest{

	private String testFile1 = "asia-no-conexa.pgmx";
	
	private String testFile2 = "optifox-tuning_v006f(PG).pgmx";
	
	private String testFile3 = "evaluationTest2.pgmx";
	
	@Test
	public void testCanoAndMoral() throws ParserException {
		ProbNet probNet;

		probNet = readProbNet(testFile1);
		testProbNet(probNet);
		
		probNet = readProbNet(testFile2);
		testProbNet(probNet);
		
		probNet = readProbNet(testFile3);
		testProbNet(probNet);
	}
	
	/**
	 * @param probNet
	 * @throws ParserException
	 */
	private void testProbNet(ProbNet probNet) throws ParserException {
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
			System.out.print(variable + ", ");
		    assertNotNull(variable);
			assertFalse(eliminatedVariables.contains(variable));
			eliminatedVariables.add (variable);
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
		System.out.println();
		assertEquals(variablesToEliminate.size(), eliminatedVariables.size());
		assertNull(variable);
	}

	/**
	 * @param probNetName
	 * @return
	 * @throws ParserException
	 */
	private ProbNet readProbNet(String probNetName) throws ParserException {
		URL url = this.getClass().getClassLoader().getResource(probNetName);
		String fileNameWithPath = url.getFile();
		return new PGMXReader().loadProbNet(fileNameWithPath).getProbNet();		
	}

	@Override
	public InferenceAlgorithm buildInferenceAlgorithm(ProbNet probNet)
			throws NotEvaluableNetworkException {
		InferenceAlgorithm inferenceAlgorithm = new VariableElimination(probNet);
		inferenceAlgorithm.setHeuristicFactory(new HeuristicFactory() {
			
			@Override
			public EliminationHeuristic getHeuristic(ProbNet probNet, List<List<Variable>> variables) {
				return new CanoMoralElimination(probNet, variables);
			}
		});
		return inferenceAlgorithm;
	}
	
}
