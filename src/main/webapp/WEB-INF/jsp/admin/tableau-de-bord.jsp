<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Tableau de bord"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Tableau de bord ${annee}</h1>
<form class="ligne" method="get" action="${ctx}/admin/tableauDeBord" style="margin-bottom:16px">
    <div><label>Année</label><input type="number" name="annee" value="${annee}" min="2020" max="2100" style="width:110px"></div>
    <button class="secondaire" type="submit">Afficher</button>
</form>

<div class="kpis">
    <div class="carte kpi"><div class="discret">Chiffre d'affaires TTC ${annee}</div>
        <div class="valeur"><fmt:formatNumber value="${totalAnnee}" maxFractionDigits="0"/> MAD</div></div>
    <c:forEach var="s" items="${vehiculesParStatut}">
        <div class="carte kpi"><div class="discret">Véhicules ${s.key}</div><div class="valeur">${s.value}</div></div>
    </c:forEach>
</div>

<div class="carte">
    <h2 style="margin-top:0">Chiffre d'affaires par mois</h2>
    <div class="barres">
        <c:forEach var="m" items="${revenuParMois}">
            <div>${m.key}</div>
            <div><div class="barre" style="width:${largeursBarres[m.key]}%"></div></div>
            <div><fmt:formatNumber value="${m.value}" maxFractionDigits="0"/> MAD</div>
        </c:forEach>
    </div>
</div>

<div class="carte">
    <h2 style="margin-top:0">Chiffre d'affaires par catégorie</h2>
    <table>
        <tr><th>Catégorie</th><th>CA TTC</th></tr>
        <c:forEach var="c" items="${revenuParCategorie}">
            <tr><td><c:out value="${c.key}"/></td><td><fmt:formatNumber value="${c.value}" maxFractionDigits="0"/> MAD</td></tr>
        </c:forEach>
    </table>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
