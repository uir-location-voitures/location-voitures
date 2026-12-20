<%@ taglib prefix="flotte" tagdir="/WEB-INF/tags" %>
<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Réserver"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Réserver : <c:out value="${vehicule.marque} ${vehicule.modele}"/></h1>
<div class="carte large">
    <flotte:photo voiture="${vehicule}" classe="photo-vehicule photo-fiche"/>
    <p class="legende"><c:out value="${vehicule.marque} ${vehicule.modele}"/></p>
    <p>Du <strong><c:out value="${dateDebut}"/></strong> au <strong><c:out value="${dateFin}"/></strong>
       · ${vehicule.tarifJournalier} MAD / jour · ${vehicule.carburant} · ${vehicule.boiteVitesse}</p>
    <c:if test="${not empty prixEstime}">
        <p>Prix estimé : <span class="total">${prixEstime} MAD TTC</span>
            <span class="discret">(hors pénalités de retard éventuelles)</span></p>
    </c:if>

    <form method="post" action="${ctx}/client/reserver">
        <input type="hidden" name="vehiculeId" value="${vehicule.id}">
        <input type="hidden" name="dateDebut" value="<c:out value='${dateDebut}'/>">
        <input type="hidden" name="dateFin" value="<c:out value='${dateFin}'/>">

        <div class="champ"><label>Kilométrage estimé pour toute la location (km) *</label>
            <input type="number" min="1" name="kmEstime" value="<c:out value='${kmEstime}'/>" required style="max-width:200px"></div>

        <label>Équipements en option</label>
        <c:forEach var="e" items="${equipements}">
            <c:set var="coche" value="false"/>
            <c:forEach var="idChoisi" items="${equipementIds}"><c:if test="${idChoisi == e.id}"><c:set var="coche" value="true"/></c:if></c:forEach>
            <div><label class="option">
                <input type="checkbox" name="equipementIds" value="${e.id}" ${coche ? 'checked' : ''}>
                <c:out value="${e.libelle}"/> (+${e.prixJournalier} MAD / jour)</label></div>
        </c:forEach>

        <p class="discret">Votre demande sera vérifiée par un agent avant confirmation.</p>
        <button type="submit">Envoyer la réservation</button>
        <a class="bouton secondaire" href="${ctx}/client/recherche?dateDebut=${dateDebut}&dateFin=${dateFin}">Retour</a>
    </form>
</div>
<p class="discret"><a href="${ctx}/catalogue/credits.html">Photos illustratives et crédits</a></p>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
