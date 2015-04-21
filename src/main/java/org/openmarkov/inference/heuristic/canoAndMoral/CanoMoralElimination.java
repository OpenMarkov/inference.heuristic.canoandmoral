/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

package org.openmarkov.inference.heuristic.canoAndMoral;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.Stack;

import javax.swing.event.UndoableEditEvent;

import org.openmarkov.core.inference.heuristic.EliminationHeuristic;
import org.openmarkov.core.model.graph.Link;
import org.openmarkov.core.model.network.Node;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.UtilMarkovNet;
import org.openmarkov.core.model.network.Variable;

/** Implements the heuristic triangulation algorithm defined by <cite>Andres 
 *  Cano and Serafin Moral</cite> in <cite>Heuristic Algorithms for the  Triangulation of Graphs</cite>
 * @author Manuel arias
 * @version 1.0
 * @since OpenMarkov 1.0 */
public class CanoMoralElimination {// extends EliminationHeuristic {

//	// Attributes
//	/** Stores a copy of the <code>Node</code> <code>Graph</code> */
//	private ProbNet graph;
//	
//	/** Localize each <code>Node</code> in the <code>Graph</code> given a <code>Variable</code> */
//	private List<Set<Node>> listOfSetsOfNodes;
//	
//	// Constructor
//	public CanoMoralElimination(ProbNet probNet, List<List<Variable>> variablesToEliminate) {
//		super(probNet, variablesToEliminate);
//		graph = probNet.copy();
//		listOfSetsOfNodes = new ArrayList<Set<Node>>(); 
//		for (List<Variable> listOfVariables : variablesToEliminate) {
//			Set<Node> nodes = new HashSet<Node>();
//			listOfSetsOfNodes.add(nodes);
//			for (Variable variable : listOfVariables) {
//				nodes.add(graph.getNode(variable));
//			}
//		}
//	}
//
//	// Methods
//	@Override
//	/** @return Next <code>Variable</code> to delete. */
//	public Variable getVariableToDelete() {
//		Set<Node> setOfNodes = getLastNonEmptySetOfNodes();
//		Node toDeleteNode = null;
//		// Heuristic algorithm from Andres Cano and Serafin Moral
//		double H6 = Double.MAX_VALUE, aux; 
//		for (Node node : setOfNodes) {
//	        double createdCliqueSize = createdCliqueSize(node);
//	        double sumCliqueSizes = sumCliqueSizes(node);
//			aux = createdCliqueSize / sumCliqueSizes;
//			if (aux < H6 && setOfNodes.contains(node)) {
//				H6 = aux;
//				toDeleteNode = node;
//			}
//		}
//		return toDeleteNode != null ? toDeleteNode.getVariable() : null;
//	}
//
//	/**
//	 * @return Set of Nodes to explore
//	 */
//	private Set<Node> getLastNonEmptySetOfNodes() {
//		int indexSetsOfNodes = listOfSetsOfNodes.size();
//		while (listOfSetsOfNodes.get(indexSetsOfNodes - 1).isEmpty() && indexSetsOfNodes > 0) {
//			indexSetsOfNodes--;
//		}
//		return listOfSetsOfNodes.get(indexSetsOfNodes - 1);
//	}
//
//	/** Calculates the heuristic metric <i>S(i)</i>: size of the clique created
//	 *   by deleting the <i>i</i> node
//	 * @return The heuristic metric <i>S(i)</i>. <code>long</code>.
//	 * @param toDeleteNode. <code>Node</code> */
//	private long createdCliqueSize(Node toDeleteNode) {
//		Set<Node> neighbors = new HashSet<Node>(toDeleteNode.getNeighbors());
//		return cliqueSize(neighbors);
//	}
//	
//	/** @param nodes is a generic <code>Collection</code> 
//	 * of <code>Node</code>s.
//	 * @return A <code>long</code> integer. Clique size = the product of the 
//	 * cardinalities of the variables stored in the nodes. */
//	private static long cliqueSize(Collection<Node> nodes) {
//		int result = 1;
//		for (Node node : nodes) {
//			result *= node.getVariable().getNumStates();
//		}
//		// Get neighbors of nodes in graph and check if they are part of the clique
//		return result;
//	}
//	
//	public String toString() {
//		return nodesToEliminate.toString();
//	}
//	
//	/** Applies the algorithm
//	 * @return A triangulated undirected graph. <code>Graph</code>. 
//	 */
//	private ProbNet getTriangulatedGraph() {
//		List<Node> deletionSequence = getDeletionSequence();
//		triangulate(deletionSequence);
//		return markovNet;
//	}
//	
//    /**
//     * Triangulate the graph given the deletion sequence
//     * @param deletionSequence <code>ArrayList</code> of <code>Node</code>s.
//     */
//    private void triangulate (List<Node> deletionSequence) {
//        // Creates an array of booleans for each node in the deletion sequence
//        List<Node> nodeList = markovNet.getNodes ();
//        int nodeListSize = nodeList.size ();
//        HashMap<Integer, Node> eliminated = new HashMap<Integer, Node> (nodeListSize);
//        for (Node toDelete : deletionSequence)
//        {
//            // Collect the neighbors nodes to each node in the deletion sequence
//            List<Node> notDeletedNeighbors = collectNeighbors (eliminated, toDelete);
//            // Adds links between the collected filtered nodes
//            createClique (notDeletedNeighbors);
//        }
//    }
//	
//	/** Collect the neighbors nodes of a node that belogns to the deletion 
//	 *  sequence excluding the nodes of the eliminated array. 
//     * @param eliminated (<code>HashMap</code> with key = <code>Integer</code>
//     *  and value = <code>Node</code>)
//	 * @param nodeToDelete <code>Node</code>.
//     * @return Not deleted neighbors (an <code>ArrayList</code> of 
//     *  <code>node</code>s) */
//	private List<Node> collectNeighbors(HashMap<Integer, Node> eliminated, 
//		    Node nodeToDelete) {
//    	List<Node> neighbors = nodeToDelete.getNeighbors();
//    	eliminated.put(nodeToDelete.hashCode(), nodeToDelete);//Delete this node
//    	List<Node> notDeletedNeighbors = new ArrayList<Node>();
//    	for (Node node:neighbors) { // Filter the collected nodes
//    		if (!eliminated.containsValue(node)) {
//    			notDeletedNeighbors.add(node);
//    		}
//    	}
//		return notDeletedNeighbors;
//	}
//	
//	/** Creates undirected links between each pair of nodes in the collection 
//	 *  received if them does not exists.
//	 * @param nodes <code>Collection</code> of <code>? extends Node</code>s. */
//	private void createClique(Collection<? extends Node> nodes) {
//    	for (Node node1 : nodes) {
//        	for (Node node2 : nodes) {
//        		if ((node1 != node2) && (!node1.isSibling(node2))) {
//        			try { // Adds an undirected link
//            			new Link<Node>(node1, node2, false); 
//        			} catch (Exception exception) {
//        			}
//        		}
//        	}        		
//    	}		
//	}
//
//	/** @return An ordered list of nodes in an <code>ArrayList</code> */
//	private List<Node> getDeletionSequence() {
//	    List<Node> nodesUndirected = markovNet.getNodes();
//	    int numNodes = nodesUndirected.size();
//	    int[] ordering = new int[numNodes];
//	    List<Node> deletionSequence = new ArrayList<Node>(numNodes);
//	    
//	    List<Variable> variablesUndirected = new ArrayList<Variable>(numNodes);
//	    for (Node node : nodesUndirected) {
//	        variablesUndirected.add(node.getVariable());
//	    }
//	    
//	    // Builds the deletion sequence
//	    for (int i = 0; i < numNodes; i++) {
//	    	Node toDeleteNode = 
//	    		markovNet.getNode(getVariableToDelete());
//	    	
//	        // Store the node
//	        ordering[i] = variablesUndirected.indexOf(
//	            toDeleteNode.getVariable());
//	        
//	        // Create a clique with the siblings of this node
//	        List<Node> siblings = toDeleteNode.getSiblings();
//	        createClique(siblings);
//	        
//	        // Eliminate the node and its links
//			markovNet.removeLinks(toDeleteNode);
//	    }
//	    markovNet = UtilMarkovNet.getMarkovNet(probNet);
//	    
//	    // Builds the pointers array to the deletion sequence from the ordering
//	    nodesUndirected = markovNet.getNodes();
//	    for (int i = 0; i < numNodes; i++) {
//	        deletionSequence.add(nodesUndirected.get(ordering[i]));
//	    }
//	    return deletionSequence;
//	}
//
//	/** Calculates the heuristic metric <i>C(i)</i>: sum of clique sizes in the 
//	 *   subgraph of <i>X<sub>i</sub></i> and its adjacent nodes.
//	 * @param center. <code>Node</code> */
//	private long sumCliqueSizes(Node centerNode) {
//		// Initialize
//		long sumCliqueSizes = 0;
//		HashMap<Variable, Set<Variable>> subGraph = getSubGraph(centerNode);
//		Stack<HashSet<Variable>> expandableCliques = 
//				getInitialExpandableCliques(centerNode.getVariable(), subGraph);
//		HashSet<HashSet<Variable>> maximalCliques = new HashSet<HashSet<Variable>>(); 
//		
//		while (!expandableCliques.isEmpty()) {
//			HashSet<Variable> clique = expandableCliques.pop();
//			Set<Variable> notInCliqueVariables = new HashSet<Variable>(subGraph.keySet());
//			notInCliqueVariables.removeAll(clique);
//			boolean maximalClique = true;
//			for (Variable notInCliqueVariable : notInCliqueVariables) {
//				boolean isNeighbor = isNeighbor(notInCliqueVariable, clique, subGraph);
//				maximalClique &= !isNeighbor;
//				if (isNeighbor) {
//					HashSet<Variable> newClique = new HashSet<Variable>(clique);
//					newClique.add(notInCliqueVariable);
//					expandableCliques = addExpandableClique(expandableCliques, newClique);
//				}
//			}
//			if (maximalClique) {
//				maximalCliques.add(clique);
//			}
//		}
//
//		for (HashSet<Variable> clique : maximalCliques) {
//			sumCliqueSizes += cliqueVariablesSize(clique);
//		}
//		return sumCliqueSizes;
//	}
//
//	/** Add <code>newClique</code> to <code>expandableCliques</code>, 
//	 * removing from <code>expandableCliques</code> the cliques whose variables are included in <code>newClique</code>.
//	 * @param expandableCliques. <code>Stack<code> of <code>HashSet</code> of <code>Variable</code>
//	 * @param newClique. <code>HashSet</code> of <code>Variable</code> */
//	private Stack<HashSet<Variable>> addExpandableClique(Stack<HashSet<Variable>> expandableCliques,
//			HashSet<Variable> newClique) {
//		Stack<HashSet<Variable>> newExpandableCliques = new Stack<HashSet<Variable>>();
//		for (HashSet<Variable> clique : expandableCliques) {
//			if (!newClique.containsAll(clique)) {
//				newExpandableCliques.add(clique);
//			}
//		}
//		newExpandableCliques.add(newClique);
//		return newExpandableCliques;
//	}
//
//	/** Look if a variable is neighbor of all the nodes in the clique.
//	 * @param variable. <code>Variable</code>
//	 * @param clique. <code>HashSet</code> of <code>Variable</code>
//	 * @param subGraph. Contains the neighbors of each node. 
//	 * @return is neighbor. <code>boolean</code>.	 */
//	private boolean isNeighbor(Variable variable,
//			HashSet<Variable> clique, HashMap<Variable, Set<Variable>> subGraph) {
//		boolean isNeighbor = true;
//		for (Iterator<Variable> i = clique.iterator(); isNeighbor && i.hasNext(); ) {
//			Variable cliqueVariable = i.next();
//			isNeighbor &= subGraph.get(cliqueVariable).contains(variable);
//		}
//		return isNeighbor;
//	}
//
//	/** Create a structure that contains the neighborgs of each variable in a subgraph.
//	 * @param centerNode. <code>Node</code>
//	 * @return <code>HashMap</code> with key = <code>Variable</code> 
//	 *  of <code>Set</code> of <code>Variable</code> */
//	private HashMap<Variable, Set<Variable>> getSubGraph(Node centerNode) {
//		Set<Node> subGraphNodes = new HashSet<Node>(centerNode.getNeighbors());
//		subGraphNodes.add(centerNode);
//		HashMap<Variable, Set<Variable>> subGraph = new HashMap<Variable, Set<Variable>>();
//		for (Node subGraphNode : subGraphNodes) {
//			// A intersection B = B - (B - A)
//			HashSet<Node> neighborsMinusSubGraphNeighbors =	new HashSet<Node>(subGraphNode.getNeighbors());
//			neighborsMinusSubGraphNeighbors.removeAll(subGraphNodes);
//			HashSet<Node> intersectionNeighborsNodes = new HashSet<Node>(subGraphNode.getNeighbors());
//			intersectionNeighborsNodes.removeAll(neighborsMinusSubGraphNeighbors);
//			// Get variables from intersection
//			HashSet<Variable> intersectionVariableNeighbors = new HashSet<Variable>();
//			for (Node intersectionNeighborNode : intersectionNeighborsNodes) {
//				intersectionVariableNeighbors.add(intersectionNeighborNode.getVariable());
//			}
//			Variable variable = subGraphNode.getVariable();
//			subGraph.put(variable, intersectionVariableNeighbors);
//		}
//		return subGraph;
//	}
//
//	/** Each initial expandable clique have two variables: the center variable and a neighbor of that variable.
//	 * @param variable. <code>Variable</code>
//	 * @param subGraph
//	 * @return A collection (Stack) of cliques (Sets). <code>Stack<code> of <code>HashSet</code> of <code>Variable</code> */
//	private Stack<HashSet<Variable>> getInitialExpandableCliques(Variable subGraphCenterVariable,
//			HashMap<Variable, Set<Variable>> subGraph) {
//		Stack<HashSet<Variable>> expandableCliques = new Stack<HashSet<Variable>>();
//		Set<Variable> neighborsOfCenterVariable = subGraph.get(subGraphCenterVariable);
//		for (Variable neighborVariable : neighborsOfCenterVariable) {
//			HashSet<Variable> expandableClique = new HashSet<Variable>();
//			expandableClique.add(subGraphCenterVariable);
//			expandableClique.add(neighborVariable);
//			expandableCliques.add(expandableClique);
//		}
//		return expandableCliques;
//	}
//
//	/**
//	 * @param clique. <code>Collection</code> of <code>Variable</code>s
//	 * @return <code>long</code> 
//	 */
//	private long cliqueVariablesSize(Collection<Variable> clique) {
//		long cliqueSize = 1;
//		for (Variable variable : clique) {
//			cliqueSize *= variable.getNumStates();
//		}
//		return cliqueSize;
//	}
//
//	/** @param event (<code>UndoableEditEvent</code>) that contains the edit
//	 *   with the <code>variableToDelete</code>. */
//	public void undoableEditHappened(UndoableEditEvent event) {
//		Variable variableToDelete = getEventVariable(event);
//		if (variableToDelete != null) {
//			Node nodeToDelete = markovNet.getNode(variableToDelete);
//			// Create a clique with the siblings of this node
//			List<Node> siblings = nodeToDelete.getSiblings();
//			createClique(siblings);
//
//			// Eliminate the node and its links
//			markovNet.removeNode(nodeToDelete);
//			nodesToEliminate.remove(nodeToDelete);
//			List<Variable> variables = getLastNonEmptySetOfNodes();
//			variables.remove(variableToDelete);
//		}
//	}
//
//	public void undoEditHappened(UndoableEditEvent event) {
//	}
//	
//	/** It does nothing.
//	 * @param event <code>UndoableEditEvent</code>. */
//	public void undoableEditWillHappen(UndoableEditEvent event) {
//	}
	
}
