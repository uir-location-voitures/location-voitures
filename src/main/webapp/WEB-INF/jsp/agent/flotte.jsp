<%@ taglib prefix="flotte" tagdir="/WEB-INF/tags" %>
<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Flotte"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Flotte (${fn:length(vehicules)} véhicules)</h1>
<p><a class="bouton" href="${ctx}/agent/vehicule">+ Ajouter un véhicule</a></p>
<div class="defilement">
<table>
    <tr><th>Véhicule</th><th>Immatriculation</th><th>Catégorie</th><th>Carburant / boîte</th><th>Tarif / jour</th><th>Kilométrage</th><th>Statut</th><th></th></tr>
    <c:forEach var="v" items="${vehicules}">
        <tr>
            <td>
                <div class="cellule-vehicule">
                    <flotte:photo voiture="${v}" classe="vignette"/>
                    <div><strong><c:out value="${v.marque} ${v.modele}"/></strong><div class="discret">${v.nbPlaces} places</div></div>
                </div>
            </td>
            <td><c:out value="${v.immatriculation}"/></td>
            <td><c:out value="${v.categorie.libelle}"/></td>
            <td>${v.carburant} / ${v.boiteVitesse}</td>
            <td>${v.tarifJournalier} MAD</td>
            <td>${v.kilometrage} km</td>
            <td>
                <c:choose>
                    <c:when test="${v.statut == 'DISPONIBLE'}"><span class="badge vert">DISPONIBLE</span></c:when>
                    <c:when test="${v.statut == 'LOUE'}"><span class="badge orange">LOUÉ</span></c:when>
                    <c:otherwise><span class="badge rouge">EN MAINTENANCE</span></c:otherwise>
                </c:choose>
            </td>
            <td>
                <div class="actions-ligne">
                    <a class="bouton petit secondaire" href="${ctx}/agent/vehicule?id=${v.id}">Modifier</a>
                    <a class="bouton petit secondaire" href="${ctx}/agent/maintenances?id=${v.id}">Maintenance</a>
                    <%-- Le lien ouvre seulement la page de confirmation : rien n'est supprimé par un GET --%>
                    <a class="bouton petit secondaire" style="color:var(--rouge)" href="${ctx}/agent/confirmerSuppression?id=${v.id}">Supprimer</a>
                </div>
            </td>
        </tr>
    </c:forEach>
</table>
</div>
<p class="discret"><a href="${ctx}/catalogue/credits.html">Photos illustratives et crédits</a></p>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
