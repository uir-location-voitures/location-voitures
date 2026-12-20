<%@ taglib prefix="flotte" tagdir="/WEB-INF/tags" %>
<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Rechercher un véhicule"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Rechercher un véhicule</h1>
<div class="carte">
    <form class="ligne" method="get" action="${ctx}/client/recherche">
        <div><label>Du</label><input type="date" name="dateDebut" value="<c:out value='${dateDebut}'/>" required></div>
        <div><label>Au (jour de retour)</label><input type="date" name="dateFin" value="<c:out value='${dateFin}'/>" required></div>
        <div><label>Catégorie</label>
            <select name="categorieId">
                <option value="">Toutes</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${categorieId == cat.id ? 'selected' : ''}><c:out value="${cat.libelle}"/></option>
                </c:forEach>
            </select></div>
        <div><label>Carburant</label>
            <select name="carburant">
                <option value="">Tous</option>
                <c:forEach var="x" items="${carburants}"><option ${carburant == x ? 'selected' : ''}>${x}</option></c:forEach>
            </select></div>
        <div><label>Boîte</label>
            <select name="boite">
                <option value="">Toutes</option>
                <c:forEach var="x" items="${boites}"><option ${boite == x ? 'selected' : ''}>${x}</option></c:forEach>
            </select></div>
        <div><label>Prix min / jour (MAD)</label><input type="number" min="0" name="prixMin" value="<c:out value='${prixMin}'/>" style="width:130px"></div>
        <div><label>Prix max / jour (MAD)</label><input type="number" min="0" name="prixMax" value="<c:out value='${prixMax}'/>" style="width:130px"></div>
        <button type="submit">Rechercher</button>
    </form>
</div>

<p class="discret">${fn:length(vehicules)} véhicule(s) disponible(s) du <c:out value="${dateDebut}"/> au <c:out value="${dateFin}"/>.</p>
<div class="vehicules">
    <c:forEach var="v" items="${vehicules}">
        <div class="carte vehicule">
            <flotte:photo voiture="${v}" classe="photo-vehicule"/>
            <h3><c:out value="${v.marque} ${v.modele}"/></h3>
            <div class="discret"><c:out value="${v.categorie.libelle}"/> · ${v.carburant} · ${v.boiteVitesse} · ${v.nbPlaces} places</div>
            <div class="prix">${v.tarifJournalier} MAD <span class="discret">/ jour</span></div>
            <a class="bouton" href="${ctx}/client/reservation?vehiculeId=${v.id}&dateDebut=${dateDebut}&dateFin=${dateFin}">Réserver</a>
        </div>
    </c:forEach>
</div>
<c:if test="${empty vehicules}"><div class="carte">Aucun véhicule disponible pour ces critères. Essayez d'autres dates.</div></c:if>
<p class="discret"><a href="${ctx}/catalogue/credits.html">Photos illustratives et crédits</a></p>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
