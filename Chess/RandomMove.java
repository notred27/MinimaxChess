
public class RandomMove implements AITurn {

    @Override
    public void nextTurn(GameEngine g) {

        int choice = (int) (Math.random() * (g.validMoves.size() - 1));
        Move m = g.validMoves.get(choice);
        g.nextTurn(m.frow, m.fcol, m.trow, m.tcol);
        
    }

    @Override
    public void nextTurn(GameEngine2 g) {
        // TODO Auto-generated method stub
        
    }
    
}
