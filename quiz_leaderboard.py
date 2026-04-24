import requests
import time

# TODO: Replace with your actual registration number
REG_NO = "2024CS101" 
BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task"

def main():
    print(f"Starting Quiz Leaderboard processing for RegNo: {REG_NO}")
    
    processed_events = set()
    participant_scores = {}
    
    # 1. Poll the validator API 10 times
    for poll_index in range(10):
        print(f"Fetching poll {poll_index}...")
        url = f"{BASE_URL}/quiz/messages?regNo={REG_NO}&poll={poll_index}"
        
        try:
            response = requests.get(url)
            if response.status_code == 200:
                data = response.json()
                events = data.get("events", [])
                
                for event in events:
                    round_id = event.get("roundId")
                    participant = event.get("participant")
                    score = event.get("score")
                    
                    # 3. Deduplicate API response data using (roundId + participant)
                    unique_key = f"{round_id}_{participant}"
                    
                    if unique_key not in processed_events:
                        processed_events.add(unique_key)
                        # 4. Aggregate scores per participant
                        participant_scores[participant] = participant_scores.get(participant, 0) + score
                    else:
                        print(f"Duplicate event ignored: {unique_key}")
            else:
                print(f"Failed to fetch poll {poll_index}. Status code: {response.status_code}")
                print(f"Response: {response.text}")
                
        except Exception as e:
            print(f"Error fetching poll {poll_index}: {e}")
            
        if poll_index < 9:
            print("Waiting 5 seconds before next poll...")
            time.sleep(5)
            
    # 5. Generate leaderboard sorted by totalScore (descending)
    leaderboard = sorted(
        [{"participant": p, "totalScore": s} for p, s in participant_scores.items()],
        key=lambda x: x["totalScore"],
        reverse=True
    )
    
    # 6. Compute total score across all users
    total_score = sum(participant_scores.values())
    
    print("\n--- Final Leaderboard ---")
    for entry in leaderboard:
        print(f"{entry['participant']}: {entry['totalScore']}")
    print(f"Total score across all users: {total_score}")
    
    # 7. Submit leaderboard once
    submit_url = f"{BASE_URL}/quiz/submit"
    submit_payload = {
        "regNo": REG_NO,
        "leaderboard": leaderboard
    }
    
    print("\nSubmitting result...")
    try:
        submit_response = requests.post(submit_url, json=submit_payload)
        print(f"Submit Response Code: {submit_response.status_code}")
        print(f"Submit Response Body: {submit_response.text}")
    except Exception as e:
        print(f"Error submitting result: {e}")

if __name__ == "__main__":
    main()
