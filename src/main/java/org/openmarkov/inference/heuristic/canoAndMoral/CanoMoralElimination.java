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
import java.util.Queue;
import java.util.Set;
import java.util.Stack;

import javax.swing.event.UndoableEditEvent;

import org.apache.log4j.Logger;
import org.openmarkov.core.inference.heuristic.EliminationHeuristic;
import org.openmarkov.core.model.graph.Graph;
import org.openmarkov.core.model.graph.Link;
import org.openmarkov.core.model.graph.Node;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.UtilMarkovNet;
import org.openmarkov.core.model.network.Variable;

/** Implements the heuristic triangulation algorithm defined by <cite>Andres 
 *  Cano and Serafin Moral</cite> in <cite>Heuristic Algorithms for the 
 *  Triangulation of Graphs</cite>
 * @author manuel
 * @author fjdiez
 * @version 1.0
 * @since OpenMarkov 1.0 */
public class CanoMoralElimination extends EliminationHeuristic {

	// Attributes
	/** The <code>Graph</code> triangulated. */
	private ProbNet markovNet;
	
	private List<ProbNode> nodesToEliminate;
	
	private Logger logger;
	
    // Constructor
	/** @param probNet <code>ProbNet</code>.
	 * @param setsOfVariablesToEliminate <code>ArrayList</code> of 
	 *  <code>Variable</code> 
	 * @throws NotEnoughMemoryException */
	public CanoMoralElimination(ProbNet probNet, 
			List<List<Variable>> setsOfVariablesToEliminate) {
		super(probNet, setsOfVariablesToEliminate);
		// Creates an undirected to be graph used for triangulation
		markovNet= UtilMarkovNet.getMarkovNet(probNet);
		nodesToEliminate = new ArrayList<ProbNode>();
		for (List<Variable> array : setsOfVariablesToEliminate) {
			for (Variable variable : array) {
				nodesToEliminate.add(markovNet.getProbNode(variable));
			}
		}
		
		logger = Logger.getLogger(CanoMoralElimination.class);
	}
	
	// Methods
	/** Applies the algorithm
	 * @return A triangulated undirected graph. <code>Graph</code>. 
	 * @throws NotEnoughMemoryException */
	public Graph getTriangulatedGraph() {
		List<ProbNode> deletionSequence = getDeletionSequence();
		triangulate(deletionSequence);
		return markovNet.getGraph();
	}
	
	/** It does nothing.
	 * @param event <code>UndoableEditEvent</code>. */
	public void undoableEditWillHappen(UndoableEditEvent event) {
	}
	
	/** @param event (<code>UndoableEditEvent</code>) that contains the edit
	 *   with the <code>variableToDelete</code>. */
	public void undoableEditHappened(UndoableEditEvent event) {
		Variable variableToDelete =getEventVariable(event);
		if (variableToDelete != null) {
			ProbNode nodeToDelete = markovNet.getProbNode(variableToDelete);
			// Create a clique with the siblings of this node
			List<Node> siblings = nodeToDelete.getNode().getSiblings();
			createClique(siblings);

			// Eliminate the node and its links
			markovNet.getGraph().removeLinks(nodeToDelete.getNode());
			markovNet.removeProbNode(nodeToDelete);
			nodesToEliminate.remove(nodeToDelete);
		}
	}

    /**
     * Triangulate the graph given the deletion sequence
     * @param deletionSequence <code>ArrayList</code> of <code>Node</code>s.
     */
    public void triangulate (List<ProbNode> deletionSequence)
    {
        // Creates an array of booleans for each node in the deletion sequence
        List<ProbNode> nodeList = markovNet.getProbNodes ();
        int nodeListSize = nodeList.size ();
        HashMap<Integer, Node> eliminated = new HashMap<Integer, Node> (nodeListSize);
        for (ProbNode toDelete : deletionSequence)
        {
            // Collect the neighbors nodes to each node in the deletion sequence
            List<Node> notDeletedNeighbors = collectNeighbors (eliminated, toDelete.getNode ());
            // Adds links between the collected filtered nodes
            createClique (notDeletedNeighbors);
        }
    }
	
	@Override
	/** @return Next <code>Variable</code> to delete. */
	public Variable getVariableToDelete() {
		ProbNode toDeleteNode = null;
		// Heuristic algorithm from Andres Cano and Serafin Moral
		double H6 = Double.MAX_VALUE, aux; 
		for (ProbNode node : nodesToEliminate) {
	        double createdCliqueSize = createdCliqueSize(node);
	        double sumCliqueSizes = sumCliqueSizes(node);
			aux = createdCliqueSize / sumCliqueSizes;
			if (aux < H6) {
				H6 = aux;
				toDeleteNode = (ProbNode)node;
			}
		}
		if (toDeleteNode != null) {
			return toDeleteNode.getVariable();
		}
		else return null;
	}

	/** Collect the neighbors nodes of a node that belogns to the deletion 
	 *  sequence excluding the nodes of the eliminated array. 
     * @param eliminated (<code>HashMap</code> with key = <code>Integer</code>
     *  and value = <code>Node</code>)
	 * @param nodeToDelete <code>Node</code>.
     * @return Not deleted neighbors (an <code>ArrayList</code> of 
     *  <code>node</code>s) */
	public List<Node> collectNeighbors(HashMap<Integer, Node> eliminated, 
		    Node nodeToDelete) {
    	List<Node> neighbors = nodeToDelete.getNeighbors();
    	eliminated.put(nodeToDelete.hashCode(), nodeToDelete);//Delete this node
    	List<Node> notDeletedNeighbors = new ArrayList<Node>();
    	for (Node node:neighbors) { // Filter the collected nodes
    		if (!eliminated.containsValue(node)) {
    			notDeletedNeighbors.add(node);
    		}
    	}
		return notDeletedNeighbors;
	}
	
	/** Creates undirected links between each pair of nodes in the collection 
	 *  received if them does not exists.
	 * @param nodes <code>Collection</code> of <code>? extends Node</code>s. */
	public void createClique(Collection<? extends Node> nodes) {
    	for (Node node1 : nodes) {
        	for (Node node2 : nodes) {
        		if ((node1 != node2) && (!node1.isSibling(node2))) {
        			try { // Adds an undirected link
            			new Link(node1, node2, false); 
        			} catch (Exception exception) {
        				logger.fatal(exception);
        			}
        		}
        	}        		
    	}		
	}

	/** @return An ordered list of nodes in an <code>ArrayList</code> 
	 * @throws NotEnoughMemoryException */
	private List<ProbNode> getDeletionSequence() {
	    List<ProbNode> nodesUndirected = markovNet.getProbNodes();
	    int numNodes = nodesUndirected.size();
	    int[] ordering = new int[numNodes];
	    List<ProbNode> deletionSequence = new ArrayList<ProbNode>(numNodes);
	    
	    List<Variable> variablesUndirected = new ArrayList<Variable>(numNodes);
	    for (ProbNode node : nodesUndirected) {
	        variablesUndirected.add(node.getVariable());
	    }
	    
	    // Builds the deletion sequence
	    for (int i = 0; i < numNodes; i++) {
	    	ProbNode toDeleteNode = 
	    		markovNet.getProbNode(getVariableToDelete());
	    	
	        // Store the node
	        ordering[i] = variablesUndirected.indexOf(
	            toDeleteNode.getVariable());
	        
	        // Create a clique with the siblings of this node
	        List<Node> siblings = toDeleteNode.getNode().getSiblings();
	        createClique(siblings);
	        
	        // Eliminate the node and its links
			markovNet.getGraph().removeLinks(toDeleteNode.getNode());
	    }
	    markovNet = UtilMarkovNet.getMarkovNet(probNet);
	    
	    // Builds the pointers array to the deletion sequence from the ordering
	    nodesUndirected = markovNet.getProbNodes();
	    for (int i = 0; i < numNodes; i++) {
	        deletionSequence.add(nodesUndirected.get(ordering[i]));
	    }
	    return deletionSequence;
	}

	/** Calculates the heuristic metric <i>S(i)</i>: size of the clique created
	 *   by deleting the <i>i</i> node
	 * @return The heuristic metric <i>S(i)</i>. <code>long</code>.
	 * @param toDeleteNode. <code>ProbNode</code> */
	private long createdCliqueSize(ProbNode toDeleteNode) {
		List<Node> neighbors = toDeleteNode.getNode().getNeighbors();
		return cliqueSize(neighbors);
	}
	
	/** Calculates the heuristic metric <i>C(i)</i>: sum of clique sizes in the 
	 *   subgraph of <i>X<sub>i</sub></i> and its adjacent nodes.
	 * @param center. <code>ProbNode</code> */
	private long sumCliqueSizes(ProbNode centerProbNode) {
		// Obtains the subgraph
        List<Node> subgraph = centerProbNode.getNode().getNeighbors();
        List<HashSet<Node>> cliques;
        cliques = getSubgraphCliques(centerProbNode.getNode(), subgraph);  
        long sum = 0;
        for (HashSet<Node> clique : cliques) {
            sum += cliqueSize(clique);
        }
		return sum;
	}
	
    /** A node (called center) and its neighbors constitute a subgraph. 
     *   This method calculates the subgraph cliques.
     * @param center
     * @param subgraph The <code>center</code> neighbors
     * @return An <code>ArrayList</code> with the cliques in 
     *   <code>HashSet</code>s */
    private List<HashSet<Node>> getSubgraphCliques(Node center, List<Node> subgraph) {
        List<HashSet<Node>> cliques = new ArrayList<HashSet<Node>>();
        List<HashSet<Node>> newCliques;
        // First clique
        HashSet<Node> firstClique = new HashSet<Node>();
        firstClique.add(center);
        cliques.add(firstClique);
        
        // For each node adds that node to each clique (if it is possible). 
        // Otherwise creates a new clique with the intersection of the neighbors
        // of that node with the clique
        for (Node node : subgraph) {
            newCliques = new ArrayList<HashSet<Node>>();
            HashSet<Node> siblingsNode = 
                new HashSet<Node>(node.getSiblings());
            for (HashSet<Node> clique : cliques) {
                if (siblingsNode.containsAll(clique)) {
                    clique.add(node);
                } else {
                    HashSet<Node> newClique = new HashSet<Node>(clique);
                    newClique.retainAll(siblingsNode);
                    newClique.add(node);
                    newCliques.add(newClique);
                }
            }
            
            // Elimination of redundant cliques
            int numNewCliques = newCliques.size();
            boolean[] eliminated = new boolean[numNewCliques];
            for (int i = 0; i < numNewCliques; i++) {
                eliminated[i] = false;
            }
            ArrayList<HashSet<Node>> toEliminate = 
                new ArrayList<HashSet<Node>>();
            for (int i = 0; i < numNewCliques - 1; i++) {
                if (!eliminated[i]) {
                    HashSet<Node> clique_i = newCliques.get(i);
                    for (int j = i + 1; j < numNewCliques; j++) {
                        if (!eliminated[j]) {
                            HashSet<Node> clique_j = newCliques.get(j);
                            if (clique_i.containsAll(clique_j)) {
                                toEliminate.add(clique_j);
                                eliminated[j] = true;
                            } else {
                                if (clique_j.containsAll(clique_i)) {
                                    toEliminate.add(clique_i);
                                    eliminated[i] = true;
                                }
                            }
                        }
                    }
                }
            }
            for (HashSet<Node> clique : toEliminate) {
                newCliques.remove(clique);
            }
            
            // Elimination of newCliques included in Cliques or viceversa
            numNewCliques = newCliques.size();
            int numCliques = cliques.size();
            eliminated = new boolean[numCliques];
            boolean[] eliminatedNew = new boolean[numNewCliques];
            for (int i = 0; i < numCliques; i++) {
                eliminated[i] = false;
            }
            for (int i = 0; i < numNewCliques; i++) {
                eliminatedNew[i] = false;
            }
            toEliminate = new ArrayList<HashSet<Node>>();
            ArrayList<HashSet<Node>> toEliminateNew = 
                new ArrayList<HashSet<Node>>();
            // Comparison between new and old cliques
            for (int i = 0; i < numNewCliques; i++) {
                if (!eliminatedNew[i]) {
                    HashSet<Node> newClique = newCliques.get(i);
                    for (int j = 0; j < numCliques; j++) {
                        if (!eliminated[j]) {
                            HashSet<Node> clique = cliques.get(j);
                            if (newClique.containsAll(clique)) {
                                eliminated[j] = true;
                                toEliminate.add(clique);
                            } else {
                                if (clique.containsAll(newClique)) {
                                    eliminatedNew[i] = true;
                                    toEliminateNew.add(newClique);
                                    j = numCliques;
                                }
                            }
                        }
                    }
                }
            }
            
            // Eliminate redundant cliques
            for (HashSet<Node> clique:toEliminate) {
                cliques.remove(clique);
            }
            for (HashSet<Node> clique:toEliminateNew) {
                newCliques.remove(clique);
            }
            
            // Adds the new cliques to cliques collection
            cliques.addAll(newCliques);
        }
        
        return cliques;
    }

	/** @param nodes is a generic <code>Collection</code> 
	 * of <code>Node</code>s.
	 * @return A <code>long</code> integer. Clique size = the product of the 
	 * cardinalities of the variables stored in the nodes. */
	public static long cliqueSize(Collection<Node> nodes) {
		int result = 1;
		for (Node node : nodes) {
			ProbNode probNode = (ProbNode)node.getObject();
			result *= probNode.getVariable().getNumStates();
		}
		return result;
	}
	
	public void undoEditHappened(UndoableEditEvent event) {
		// TODO Auto-generated method stub
		
	}
	
	public String toString() {
		return nodesToEliminate.toString();
	}
    
	
	
	
	
	
	
	/** Calculates the heuristic metric <i>C(i)</i>: sum of clique sizes in the 
	 *   subgraph of <i>X<sub>i</sub></i> and its adjacent nodes.
	 * @param center. <code>ProbNode</code> */
	private long sumCliqueSizes2(ProbNode centerProbNode) {
		// Initialize
		long sumCliqueSizes = 0;
		HashMap<Variable, Set<Variable>> subGraph = getSubGraph(centerProbNode);
		Stack<HashSet<Variable>> expandableCliques = 
				getInitialExpandableCliques(centerProbNode.getVariable(), subGraph);
		HashSet<HashSet<Variable>> maximalCliques = new HashSet<HashSet<Variable>>(); 
		
		while (!expandableCliques.isEmpty()) {
			Set<Variable> clique = expandableCliques.pop();
			// TODO move to method:
			Set<Variable> notInCliqueVariables = new HashSet<Variable>(subGraph.keySet());
			notInCliqueVariables.removeAll(clique);
			for (Variable variable : notInCliqueVariables) {
				boolean isNeighbourg = true;
				for (Iterator<Variable> i = clique.iterator(); isNeighbourg && i.hasNext(); ) {
					Variable cliqueVariable = i.next();
//					isNeighbourg &= subGraph.get(cliqueVariable).contains(o) TODO Continue
				}
			}
			// Get variables not in ... 
		}
		
		// TODO finish
		return sumCliqueSizes;
	}

	private HashMap<Variable, Set<Variable>> getSubGraph(ProbNode centerProbNode) {
		HashMap<Variable, Set<Variable>> subGraph = new HashMap<Variable, Set<Variable>>();
		// TODO
		return null;
	}

	private Stack<HashSet<Variable>> getInitialExpandableCliques(Variable variable,
			HashMap<Variable, Set<Variable>> subGraph) {
		// TODO Auto-generated method stub
		return null;
	}

		
		
		
		
		



}
