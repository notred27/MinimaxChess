import java.util.Collections;



public class HighestMove implements AITurn{

    @Override
    public void nextTurn(GameEngine g) {

        Collections.shuffle(g.validMoves);

        Move m = g.validMoves.get(0);

        for (int i = 1; i < g.validMoves.size(); i++) {
            Move cur = g.validMoves.get(i);
            
            if (cur.piece > m.piece && (Math.abs(cur.piece) != 6)) {
                m = cur;
            }
        }

        g.nextTurn(m.frow, m.fcol, m.trow, m.tcol);
        
    }

    @Override
    public void nextTurn(GameEngine2 g) {
        // TODO Auto-generated method stub
        
    }
    
}
