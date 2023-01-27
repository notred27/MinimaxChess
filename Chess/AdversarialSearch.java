public class AdversarialSearch implements AITurn {

    @Override
    public void nextTurn(GameEngine g) {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void nextTurn(GameEngine2 g) {
        // TODO Auto-generated method stub
        int index = g.miniMaxAlphaBeta(1, g.curState.getCopy());
        g.getValidMoves(g.curState);
        Move m = g.curState.validMoves.get(index);

       g.makeMove(g.curState, m.frow, m.fcol, m.trow, m.tcol, true);
       g.curState.turn = !g.curState.turn;
        //printGame(curState);
        
    }
    
}