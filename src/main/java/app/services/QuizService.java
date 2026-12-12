package app.services;

import app.dao.CocktailCandidate;
import app.dao.CocktailDAO;
import app.dto.CocktailDTO;
import app.dto.QuizAnswerDTO;
import app.exceptions.ApiException;
import app.strategies.ScoringStrategy;
import io.javalin.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class QuizService {

    // Tolerance when comparing distances, since doubles are not always exact
    private static final double EPSILON = 1e-9;

    private final CocktailDAO cocktailDAO;
    private final ScoringStrategy scoringStrategy;
    private final Random random;

    /**
     * Takes a ScoringStrategy instead of making it -
     * Chose the strategy pattern when QuizService is made =
     * Example: new QuizService(new EuclideanDistanceStrategy()).
     * Made so that new strategies for calculation of distance can be added in the future if needed.
      */

    public QuizService(CocktailDAO cocktailDAO, ScoringStrategy scoringStrategy) {
        this(cocktailDAO, scoringStrategy, new Random());
    }

    /**
     * Also takes a Random, so tests can pass a Random with a fixed seed
     * and get the same result every time.
     */

    public QuizService (CocktailDAO cocktailDAO, ScoringStrategy scoringStrategy, Random random) {
        this.cocktailDAO = cocktailDAO;
        this.scoringStrategy = scoringStrategy;
        this.random = random;
    }

    public CocktailDTO findBestMatch (QuizAnswerDTO answers) {
        List<CocktailCandidate> candidates = cocktailDAO.getCandidatesForQuiz(
                answers.getCocktailFamilyId(), answers.getSpiritId());

        if (candidates.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND,
                    "No recipes match the chosen cocktail family/spirit type");
        }

        // Several cocktails can share the same (lowest) distance.
        // Collect all of them instead of keeping only the first one found.
        List<CocktailCandidate> bestMatches = new ArrayList<>();
        double bestDistance = Double.MAX_VALUE;

        for (CocktailCandidate candidate : candidates) {
            double distance = scoringStrategy.calculateDistance(
                    answers.getTasteAnswers(), candidate.getFlavorProfile());

            if (distance < bestDistance - EPSILON) {
                // New best: start a new list
                bestDistance = distance;
                bestMatches.clear();
                bestMatches.add(candidate);
            } else if (Math.abs(distance - bestDistance) < EPSILON) {
                // Tie with the current best: add to the list
                bestMatches.add(candidate);
            }
        }

        CocktailCandidate chosen = bestMatches.get(random.nextInt(bestMatches.size()));
        return CocktailDTO.fromEntity(chosen.getCocktail());
    }
}
