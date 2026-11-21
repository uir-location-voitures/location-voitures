<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Erreur"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<div class="carte etroit">
    <h1>Une erreur est survenue</h1>
    <p><c:out value="${exception.message}"/></p>
    <a class="bouton" href="${ctx}/login">Retour à l'accueil</a>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
