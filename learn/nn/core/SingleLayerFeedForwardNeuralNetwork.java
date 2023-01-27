package nn.core;

import java.util.List;
import java.util.Random;


/**
 * A SingleLayerFeedForwardNeuralNetwork is a single-layer feed-forward network
 * where all the inputs are directly connected to the outputs
 * (AIMA Section 18.7.2).
 */
public class SingleLayerFeedForwardNeuralNetwork extends FeedForwardNeuralNetwork {

	/**
	 * Construct and return a new SingleLayerFeedForwardNeuralNetwork with the given
	 * InputUnits for inputs and NeuronUnits for outputs. It's up
	 * to you to arrange the feed-forward connections between the Units
	 * properly.
	 */
	public SingleLayerFeedForwardNeuralNetwork(InputUnit[] inputs, NeuronUnit[] outputs) {
		super(new Unit[2][]);
		this.layers[0] = inputs;
		this.layers[1] = outputs;

		for (int j = 0; j < this.layers[0].length; j++) {
			for (int i = 0; i < layers[1].length; i++) {
				new Connection(layers[0][j], layers[1][i]);
			}

		}

		for (int i = 0; i < layers[1].length; i++) {
			System.out.println(layers[1][i]);
			for (int j = 0; j < layers[1][i].incomingConnections.size(); j++) {
				System.out.println("	" + layers[1][i].incomingConnections.get(j));
			}
		}
	}


	/**
	 * Print this SingleLayerFeedForwardNeuralNetwork to stdout.
	 * We output the weights on the output units in tab-delimited format:
	 * UNITNUM w_0 w_1 ... w_n.
	 */
	public void dump() {
		NeuronUnit[] outputs = this.getOutputUnits();
		for (int i = 0; i < outputs.length; i++) {
			NeuronUnit unit = outputs[i];
			System.out.print(i);
			for (Connection conn : unit.incomingConnections) {
				System.out.format("\t%.2f", conn.weight);
			}
			System.out.println();
		}
	}

	/**
	 * Train this SingleLayerFeedForwardNeuralNetwork on the given Examples,
	 * using given learning rate alpha.
	 * This means updating the weights on the output units for
	 * each example on each step.
	 */
	public void train(List<Example> examples, double alpha) {
		Random random = new Random();
		int n = examples.size();

		for (int i = 1; i <= examples.size(); i++) {
			int j = random.nextInt(n);
			Example ex = examples.get(j);
			this.train(ex, alpha);

		}

	}

	/**
	 * Train this SingleLayerFeedForwardNeuralNetwork on the given Example,
	 * using given learning rate alpha.
	 * This means updating the weights on the output units based on the example.
	 */
	public void train(Example example, double alpha) {
		NeuronUnit[] outputs = this.getOutputUnits();
		for (int j = 0; j < outputs.length; j++) {
			outputs[j].update(example.inputs, example.outputs[j], alpha);
		}
	}

	/**
	 * Run a k-fold cross-validation experiment on this
	 * SingleLayerFeedForwardNeuralNetwork using
	 * the given Examples and return the average accuracy over the k trials.
	 */
	public double kFoldCrossValidate(List<Example> examples, int k, double alpha) {
		NeuralNetwork.Trainer trainer = new NeuralNetwork.Trainer() {
			public void train(NeuralNetwork network, List<Example> examples) {
				((SingleLayerFeedForwardNeuralNetwork) network).train(examples, alpha);
			}
		};
		NeuralNetwork.Tester tester = new NeuralNetwork.Tester() {
			public double test(NeuralNetwork network, List<Example> examples) {
				return ((SingleLayerFeedForwardNeuralNetwork) network).test(examples);
			}
		};
		return super.kFoldCrossValidate(examples, k, trainer, tester);
	}

	/**
	 * Return true if this MultiLayerFeedForwardNeuralNetwork gets the right answer
	 * on the given Example.
	 * ``Getting the right answer'' depends on how the problem is represented in the
	 * network. This default implementation assumes that there is one output unit
	 * per
	 * class label (that is, a vector output). In the Example, only one of these
	 * will
	 * be 1.0 and the others will be 0.0. This method tests that the index of the
	 * output
	 * unit with the highest activation (the network's ``output'') is the index of
	 * the
	 * 1.0 in the Example's outputs.
	 * Other things are possible, in which case subclasses can override
	 * this implementation.
	 */
	@Override
	public boolean test(Example example) {
		// Propagate the example's inputs forward through the network

		// for each node i in the input layer do
		InputUnit[] inputs = this.getInputUnits();
		for (int i = 0; i < inputs.length; i++) {
			// a_i <- x_i
			inputs[i].setOutput(example.inputs[i]);
		}

		// for each node j in layer l do
		for (int j = 0; j < this.layers[1].length; j++) {
			Unit unit = this.layers[1][j];
			// in_j <- \sum_i w_i,j a_i; a_j <- g(in_j)
			unit.run();
		}

		// Determine which output unit has highest activation
		double max = Double.NEGATIVE_INFINITY;
		int answer = -1;
		for (int i = 0; i < this.getOutputUnits().length; i++) {
			Unit unit = this.getOutputUnits()[i];
			if (unit.getOutput() > max) {
				answer = i;
				max = unit.getOutput();
			}
		}

		return (example.outputs[answer] == 1.0);
	}

}
