import React, {useEffect, useState} from "react";
import BasicAuth from "./BasicAuth";
import TokenAuth from "./TokenAuth";
import {saveCredentials, testConnection, getAuthKey} from "../api";
import Toast from "./Toast";


export interface AuthPayload {
    authType: AuthType;
    userName?: string;
    password?: string;
    apiUrl: string;
    token?: string;
    tokenType?: string;
    isAllRequiredFieldsHaveValue?: boolean;
    isCredentialsSaved?: boolean;
}

export enum AuthType {
    Basic = "Basic",
    Token = "Token",
}

const AuthPage = () => {
    const [selectedOption, setSelectedOption] = useState("Basic");
    const [showToast, setShowToast] = useState<boolean>(false);
    const [loading, setLoading] = useState(false);
    const [toastMessage, setToastMessage] = useState<string>("");
    const [toastType, setToastType] = useState<string>("error");
    const [authPayload, setAuthPayload] = useState<AuthPayload | null>(null);
    const [isConnectionSuccess, setIsConnectionSuccess] = useState<boolean>(false);
    const [isSaved, setSaved] = useState<boolean>(false);

    useEffect(() => {
        getAuth().catch(error => console.log(error));
    }, []);

    const getAuth = async () => {
        try {
             const key = await getAuthKey();
             setSelectedOption(key as AuthType);
        } catch (error) {
            console.error('Error fetching credentials:', error);
        }
    }

    const handleOptionChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        setSelectedOption(e.target.value as AuthType);
    };

    const handleResponseForSavedCred = (response: any) => {
        if (response.isSaved) {
            setToastMessage("Connection tested successfully. Changes saved!");
            setToastType("success");
            const saveButton = document.getElementById("save-button") as HTMLButtonElement;
            if (saveButton) {
                saveButton.click();
            }
           setIsConnectionSuccess(false);
           setSaved(true)
        } else if (response.errorWhileSaving) {
            setToastMessage("Test connection failed");
            setToastType("error");
        }
        setShowToast(true);
        setTimeout(() => {
            setShowToast(false);
        }, 2500);
    }

    const handleResponse = (response: any) => {
        if (response.isSuccess) {
            setToastMessage("Connection tested successfully. Please save the changes!");
            setToastType("success");
            const saveButton = document.getElementById("save-button") as HTMLButtonElement;
            if (saveButton) {
                saveButton.click();
            }
          setIsConnectionSuccess(true);
        } else if (response.errorMessage) {
            setToastMessage(response.errorMessage);
            setToastType("error");
        }
        setLoading(false);
        setShowToast(true);
        setTimeout(() => {
            setLoading(false);
            setShowToast(false);
        }, 2500);
    }

    const testApiConnection = (/* parameters */) => {
        if (authPayload) {
            testConnection(authPayload).then(response => handleResponse(response));
        }
    };

    const saveApiConnection = () => {
        if (authPayload) {
            saveCredentials(authPayload)
                .then(response => handleResponseForSavedCred(response));
        }
    };

    // Callback function to handle auth changes from the child component
    const handleAuthChange = (authPayload: AuthPayload) => {
        setAuthPayload(authPayload);
    };
    const handleTestConnectionClick = () => {
        setLoading(true);
        testApiConnection();
    };

    const handleSaveChangesClick = () => {
        saveApiConnection();
    };

    const renderComponent = () => {
        switch (selectedOption) {
            case AuthType.Basic:
                return <BasicAuth onAuthChange={handleAuthChange}/>;
            case AuthType.Token:
                return <TokenAuth onAuthChange={handleAuthChange}/>;
            default:
                return <BasicAuth onAuthChange={handleAuthChange}/>;
        }
    };

    const setToastOff = () => {
        setShowToast(false);
    }

     const isCredSaved = (): boolean =>{
            if (authPayload?.isCredentialsSaved != null) {
                return authPayload?.isCredentialsSaved;
            }
            return false;
     }

     const disableSaveButton = () : boolean =>{
        if(isConnectionSuccess){
                return false;
            }
            else if(!isCredSaved() && !isConnectionSuccess && isSaved){
                return true;
            }
           else{
                return isCredSaved() || checkMandatoryFields();
            }
     }

    const checkMandatoryFields = (): boolean => {
        if (authPayload?.isAllRequiredFieldsHaveValue != null) {
            return !authPayload?.isAllRequiredFieldsHaveValue;
        }
        return true;
    }

    return (
        <>
            <div className="authOptions">
                <div>
                    <input
                        type="radio"
                        id="basic"
                        value={AuthType.Basic}
                        checked={selectedOption === AuthType.Basic}
                        onChange={handleOptionChange}
                    />
                    <label htmlFor="basic"></label>
                    Basic
                </div>
                <div>
                    <input
                        type="radio"
                        id="token"
                        value={AuthType.Token}
                        checked={selectedOption === AuthType.Token}
                        onChange={handleOptionChange}
                    />
                     <label htmlFor="token"></label>
                    Token
                </div>
            </div>
            <div>
                {renderComponent()}
            </div>
            <div className="button-container">
                <button disabled={checkMandatoryFields() || loading} className={`test-connection-button ${loading ? 'loading' : ''}`}
                        onClick={handleTestConnectionClick}
                >
                     <span className="button-content">
                         {loading && <div className="loading-spinner"></div>}
                         Test Connection
                     </span>
                </button>
                <button disabled={disableSaveButton()} className="save-changes-button"
                        onClick={handleSaveChangesClick}
                >
                    <span>Save Changes</span>
                </button>
            </div>
            {showToast ? <div>
                <Toast message={toastMessage} type={toastType} duration={1500} onClose={setToastOff}></Toast>
            </div> : null}
        </>
    );
};

export default AuthPage;
