package tn.tp.dev.api_gateway.security;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Component;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

@Component
public class AccessRules {

    private record Rule(HttpMethod method, PathPattern pattern, Set<String> roles) {
        boolean matches(HttpMethod requestMethod, PathContainer path) {
            return method.equals(requestMethod) && pattern.matches(path);
        }
    }

    private static final PathPatternParser PARSER = PathPatternParser.defaultInstance;

    private static final List<PathPattern> PUBLIC_POSTS = List.of(
            PARSER.parse("/auth/login"),
            PARSER.parse("/auth/register"));

    private static final List<Rule> ROLE_RULES = List.of(
            new Rule(HttpMethod.POST, PARSER.parse("/auth/register-doctor"), Set.of("ADMIN")),
            new Rule(HttpMethod.POST, PARSER.parse("/doctors"), Set.of("ADMIN")),
            new Rule(HttpMethod.POST, PARSER.parse("/doctors/{id}/slots"), Set.of("DOCTOR", "ADMIN")),
            new Rule(HttpMethod.POST, PARSER.parse("/appointments"), Set.of("PATIENT")),
            new Rule(HttpMethod.GET, PARSER.parse("/notifications"), Set.of("ADMIN")));

    public boolean isPublic(HttpMethod method, PathContainer path) {
        if (HttpMethod.OPTIONS.equals(method)) {
            return true;
        }
        return HttpMethod.POST.equals(method) && PUBLIC_POSTS.stream().anyMatch(p -> p.matches(path));
    }

    public Optional<Set<String>> requiredRoles(HttpMethod method, PathContainer path) {
        return ROLE_RULES.stream()
                .filter(rule -> rule.matches(method, path))
                .findFirst()
                .map(Rule::roles);
    }
}
