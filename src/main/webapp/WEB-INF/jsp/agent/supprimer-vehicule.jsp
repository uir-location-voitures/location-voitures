<%@ taglib prefix="flotte" tagdir="/WEB-INF/tags" %>
<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Supprimer un véhicule"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Supprimer un véhicule</h1>
<div class="carte large">
    <flotte:photo voiture="${vehicule}" classe="photo-vehicule photo-fiche"/>
    <p class="legende"><c:out value="${vehicule.marque} ${vehicule.modele}"/></p>
    <p>Immatriculation : <strong><c:out value="${vehicule.immatriculation}"/></strong>
       · <c:out value="${vehicule.categorie.libelle}"/> · ${vehicule.kilometrage} km
       · réservations dans l'historique : <strong>${nombreReservations}</strong></p>

    <c:choose>
        <c:when test="${not empty motifRefus}">
            <div class="message erreur"><c:out value="${motifRefus}"/></div>
            <p><a class="bouton secondaire" href="${ctx}/agent/maintenances?id=${vehicule.id}">Mettre en maintenance</a>
               <a class="bouton secondaire" href="${ctx}/agent/flotte">Retour à la flotte</a></p>
        </c:when>
        <c:otherwise>
            <div class="carte danger-zone">
                <h2>Suppression définitive</h2>
                <p>Le véhicule, sa photo et son carnet de maintenance seront supprimés. Cette action est irréversible.</p>
                <form method="post" action="${ctx}/agent/supprimerVehicule">
                    <input type="hidden" name="id" value="${vehicule.id}">
                    <input type="hidden" name="jeton" value="${jetonCsrf}">
                    <div class="champ"><label>Pour confirmer, tapez l'immatriculation <strong><c:out value="${vehicule.immatriculation}"/></strong></label>
                        <input name="confirmation" required autocomplete="off" style="max-width:260px"></div>
                    <button class="danger plein-rouge" type="submit">Supprimer définitivement</button>
                    <a class="bouton secondaire" href="${ctx}/agent/flotte">Annuler</a>
                </form>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<p class="discret"><a href="${ctx}/catalogue/credits.html">Photos illustratives et crédits</a></p>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
