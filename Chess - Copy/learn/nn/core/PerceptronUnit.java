package nn.core;


/**
 * A PerceptronUnit is a Unit that uses a hard threshold
 * activation function.
 */
public class PerceptronUnit extends NeuronUnit {
	
	/**
	 * The activation function for a Perceptron is a hard 0/1 threshold
	 * at z=0. (AIMA Fig 18.7)
	 */
	@Override
	public double activation(double z) {
		// This must be implemented by you
		if(z > 0) {
			return 1.0;
		}
		return 0.0;
	}
	
	/**
	 * Update this unit's weights using the Perceptron learning
	 * rule (AIMA Eq 18.7).
	 * Remember: If there are n input attributes in vector x,
	 * then there are n+1 weights including the bias weight w_0. 
	 */
	@Override
	public void update(double[] x, double y, double alpha) {
		// This must be implemented by you

		
		double a = y - h_w(x);
		//System.out.println(a);
		for(int i = 1; i < this.incomingConnections.size(); i++){
			
			double tmp = getWeight(i) + alpha * (a) * x[i-1];
			
			setWeight(i, tmp);
		}

		//Constant Unit
		double con = getWeight(0) + alpha * (a) ;
		setWeight(0, con);
		
		
	}
}
