package com.vehicle.information.trending.rtoexam.rto.Task_Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.fragment.app.Fragment;
import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_DBHandler;
import com.vehicle.information.trending.rtoexam.rto.Task_Adapter.Task_QuestionListAdapter;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.R;
import java.util.ArrayList;

public class Task_QuestFragment extends Fragment {
    ListView ivQuestions;
    ArrayList questionList;
    String str_language;

    public Task_QuestFragment(String str) {
        this.str_language = str;
    }

    @Override
    public String toString() {
        if ("gujarati".equalsIgnoreCase(this.str_language)) {
            return "પ્રશ્નો";
        }
        if ("hindi".equalsIgnoreCase(this.str_language)) {
            return "प्रश्न";
        }
        return "Questions";
    }

    @Override
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View inflate = layoutInflater.inflate(R.layout.task_question_fragment, viewGroup, false);
        this.ivQuestions = inflate.findViewById(R.id.firstListView);
        this.questionList = new Task_DBHandler(getContext()).getAllQuestions();
        this.ivQuestions.setAdapter((ListAdapter) new Task_QuestionListAdapter(getActivity(), this.questionList, this.str_language));
        return inflate;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getContext() != null) {
            Task_AnalyticsManager.getInstance(getContext()).trackScreenViewManual("ExamQuestionsFragment", "Task_QuestFragment");
        }
    }
}
