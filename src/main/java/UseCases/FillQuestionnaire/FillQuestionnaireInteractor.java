package UseCases.FillQuestionnaire;

import UseCases.Core.UseCaseManager;
import UseCases.Core.UserQuestionnaireData;
import UseCases.Core.UserContainer;
import UseCases.Core.UserMatchingData;
import UseCases.Core.MatchingManager;

import java.sql.SQLException;
import java.util.HashMap;

import DataAccess.UserInfoDataAccessInterface;
import DataAccess.UserMatchingDataAccessInterface;
import Entities.User;

public class FillQuestionnaireInteractor implements FillQuestionnaireInputBoundary{
    private final UserInfoDataAccessInterface userInfoDataAccessObject;
    private final UserMatchingDataAccessInterface userMatchingDataAccessObject;
    private final FillQuestionnaireOutputBoundary presenter;

    public FillQuestionnaireInteractor(
            UserInfoDataAccessInterface userInfoDataAccessObject,
            UserMatchingDataAccessInterface userMatchingDataAccessObject,
            FillQuestionnaireOutputBoundary presenter) {
        this.userInfoDataAccessObject = userInfoDataAccessObject;
        this.userMatchingDataAccessObject = userMatchingDataAccessObject;
        this.presenter = presenter;
    }

    @Override 
    public void execute(FillQuestionnaireInputData inputData) {
        String failure = null;
        if (inputData == null
                || inputData.getWorkHabit() == null
                || inputData.getFavDrink() == null
                || inputData.getEveningHabit() == null
                || inputData.getFavConvo() == null
                || inputData.getFavDestination() == null
                || inputData.getSleepHabit() == null
                || inputData.getMilkCereal() == null) {
            failure = "Please answer all questions.";
        }

        User user = UseCaseManager.getInstance().getCurrentUser();
        if (failure == null && user == null) {
            failure = "A user must be signed up before submitting the questionnaire.";
        }

        if (failure != null) {
            presenter.prepareFailView(failure);
        } else {
            final UserQuestionnaireData questionnaireData =
                    new UserQuestionnaireData.UserQuestionnaireDataBuilder(user.getUsername())
                            .setWorkHabit(inputData.getWorkHabit())
                            .setFavDrink(inputData.getFavDrink())
                            .setEveningHabit(inputData.getEveningHabit())
                            .setFavConvo(inputData.getFavConvo())
                            .setFavDestination(inputData.getFavDestination())
                            .setSleepHabit(inputData.getSleepHabit())
                            .setMilkCereal(inputData.getMilkCereal())
                            .build();
            final UserMatchingData matchingData = new UserMatchingData(user.getUsername());

            try {
                userInfoDataAccessObject.create(questionnaireData);
                userMatchingDataAccessObject.create(matchingData);

                HashMap<String, UserContainer> userContainers = new HashMap<>();
                userContainers.put(user.getUsername(),
                        new UserContainer(user, questionnaireData, matchingData, null));
                UseCaseManager manager = UseCaseManager.getInstance();
                manager.setUserContainers(userContainers);
                manager.setCurrentOrg(user.getOrganization());
                MatchingManager.getInstance().clearCandidates();
                presenter.prepareSuccessView();
            } catch (SQLException e) {
                presenter.prepareFailView("Unable to save questionnaire and matching data.");
            }
        }
    }
}
