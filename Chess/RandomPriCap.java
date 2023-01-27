import java.util.ArrayList;
import java.util.Comparator;

public class RandomPriCap implements AITurn {

    @Override
    public void nextTurn(GameEngine g) {

        ArrayList<Move> captures = new ArrayList<Move>();
        ArrayList<Move> defends = new ArrayList<Move>();
        ArrayList<Move> both = new ArrayList<Move>();
        for(int i = 0; i < g.validMoves.size(); i++) {
            if(g.validMoves.get(i).captures()){
                captures.add(g.validMoves.get(i));
            }
            if(g.validMoves.get(i).defending()){
                defends.add(g.validMoves.get(i));
            }
            if(g.validMoves.get(i).captures() && g.validMoves.get(i).defending()) {
                both.add(g.validMoves.get(i));
            }
        }


        Comparator<Move> valueBased = new Comparator<Move>() {

            @Override
            public int compare(Move o1, Move o2) {
                return (Math.abs(o1.capturedPiece) + Math.abs(o1.piece)) - (Math.abs(o2.capturedPiece) + Math.abs(o2.piece));
            }
            
        };

        //Add some way to make sure a piece doesn't step into check

        both.sort(valueBased);
        captures.sort(valueBased);
        defends.sort(valueBased);


        if(both.size() > 0) {
            int rand = (int)(Math.random() * both.size() - 1);
            Move m = both.get(rand);
            g.nextTurn(m.frow, m.fcol, m.trow, m.tcol);

        } else if(defends.size() > 0 ) {
            int rand = (int)(Math.random() * defends.size() - 1);
            Move m = defends.get(rand);
            g.nextTurn(m.frow, m.fcol, m.trow, m.tcol);

        } else if(captures.size() > 0 ) {
            int rand = (int)(Math.random() * captures.size() - 1);
            Move m = captures.get(rand);
            g.nextTurn(m.frow, m.fcol, m.trow, m.tcol);

        } else {
            int choice = (int) (Math.random() * (g.validMoves.size() - 1));
            Move m = g.validMoves.get(choice);
            g.nextTurn(m.frow, m.fcol, m.trow, m.tcol);            
        }
        


    }

    @Override
    public void nextTurn(GameEngine2 g) {
        // TODO Auto-generated method stub
        
    }
    
}
