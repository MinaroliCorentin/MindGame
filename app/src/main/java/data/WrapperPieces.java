package data;

public class WrapperPieces {

    private int longueur ;
    private int largeur ;
    private int nbPieces ;
    private int NbPiecesLongeur ;
    private int NbPiecesLargueur ;

    public WrapperPieces(int longueur, int largeur){

        this.longueur = longueur;
        this.largeur = largeur ;

    }

    public int getLongueur() {
        return longueur;
    }

    public void setLongueur(int longueur) {
        this.longueur = longueur;
    }

    public int getLargeur() {
        return largeur;
    }

    public void setLargeur(int largeur) {
        this.largeur = largeur;
    }

    public int getNbPieces() {
        return nbPieces;
    }

    public void setNbPieces(int nbPieces) {
        this.nbPieces = nbPieces;
    }

    public int getNbPiecesLongeur() {
        return NbPiecesLongeur;
    }

    public void setNbPiecesLongeur(int nbPiecesLongeur) {
        NbPiecesLongeur = nbPiecesLongeur;
    }

    public int getNbPiecesLargueur() {
        return NbPiecesLargueur;
    }

    public void setNbPiecesLargueur(int nbPiecesLargueur) {
        NbPiecesLargueur = nbPiecesLargueur;
    }
}
