<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Toutes les locations"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Toutes les locations</h1>
<div class="carte">
    <form class="ligne" method="get" action="${ctx}/admin/locations">
        <div><label>Statut</label>
            <select name="filtreStatut">
                <option value="">Tous</option>
                <c:forEach var="s" items="${statutsLocation}">
                    <option value="${s}" ${filtreStatut == s ? 'selected' : ''}>${s}</option>
                </c:forEach>
            </select></div>
        <button class="secondaire" type="submit">Filtrer</button>
        <span class="discret">${fn:length(locations)} location(s) affichée(s) — 300 plus récentes au maximum.
            Chiffre d'affaires par mois et par catégorie : <a href="${ctx}/admin/tableauDeBord">tableau de bord</a>.</span>
    </form>
</div>
<div class="defilement">
<table>
    <tr><th>N°</th><th>Client</th><th>Véhicule</th><th>Catégorie</th><th>Agent</th><th>Départ</th><th>Retour prévu</th><th>Risque retard (IA)</th><th>Statut</th><th>Facture</th></tr>
    <c:forEach var="ligne" items="${locations}">
        <c:set var="l" value="${ligne.location}"/>
        <tr class="${l.estEnRetard() ? 'retard' : ''}">
            <td>${l.id}</td>
            <td><c:out value="${l.reservation.client.nomComplet}"/></td>
            <td><c:out value="${l.reservation.vehicule.marque} ${l.reservation.vehicule.modele}"/>
                <div class="discret"><c:out value="${l.reservation.vehicule.immatriculation}"/></div></td>
            <td><c:out value="${l.reservation.vehicule.categorie.libelle}"/></td>
            <td><c:out value="${l.agent.nomComplet}"/></td>
            <td>${fn:replace(fn:substring(l.dateDepart, 0, 16), 'T', ' ')}</td>
            <td>${l.dateRetourPrevue}</td>
            <td><c:set var="proba" value="${l.risqueRetard}"/><%@ include file="/WEB-INF/jsp/commun/badge-risque.jspf" %></td>
            <td>
                <c:choose>
                    <c:when test="${l.estEnRetard()}"><span class="badge rouge">EN RETARD (${l.joursRetard} j)</span></c:when>
                    <c:when test="${l.statut == 'EN_COURS'}"><span class="badge orange">EN COURS</span></c:when>
                    <c:otherwise><span class="badge vert">TERMINÉE</span></c:otherwise>
                </c:choose>
            </td>
            <td>
                <c:if test="${not empty ligne.facture}">
                    <a href="${ctx}/admin/facture?id=${ligne.facture.id}"><c:out value="${ligne.facture.numero}"/></a>
                    <div class="discret">${ligne.facture.montantTtc} MAD</div>
                </c:if>
            </td>
        </tr>
    </c:forEach>
</table>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
