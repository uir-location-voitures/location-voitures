
package ma.uir.awd.dao;

import ma.uir.awd.model.ModelePrediction;
import ma.uir.awd.model.TypeModele;

public interface IModelePredictionDao
        extends IGenericDao<ModelePrediction, Long> {

    ModelePrediction findActif(TypeModele type);

    void desactiverActif(TypeModele type);
    /** Dernier modèle entraîné du type donné, actif ou non. */
    ModelePrediction findDernier(TypeModele type);
}
